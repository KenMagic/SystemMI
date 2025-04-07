package pjto.SystemMI.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class ChartSingleService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=AIzaSyDkCrLNem8JiVTCjVXykAoVrEETXyRQjTM";

    public String describeChart(Map<String, Object> requestData) {
        System.out.println("🔹 Bắt đầu hàm describeChart (Single)");

        // Safely retrieve values from requestData
        String chartType = (String) requestData.get("chartType");
        String chartData = requestData.get("chartData").toString();
        String startTime = String.valueOf(requestData.get("startTime"));
        String endTime = String.valueOf(requestData.get("endTime"));
        System.out.println("chartType: " + chartType);
        System.out.println("chartData: " + chartData);
        System.out.println("startTime: " + startTime);
        System.out.println("endTime: " + endTime);


        // Check if any value is null
        if (chartType == null || chartData == null || startTime == null || endTime == null) {
            return "Dữ liệu không hợp lệ.";
        }

        System.out.println(" Biểu đồ: " + chartType);
        System.out.println(" Dữ liệu: " + chartData);
        System.out.println(" Thời gian: " + startTime + " → " + endTime);

        // AI prompt
        String prompt = String.format(
                "Đây là biểu đồ %s từ IMS với dữ liệu: %s, trong khoảng thời gian từ %s đến %s. " +
                        "Viết mô tả và đánh giá ngắn gọn trong dưới 200 chữ. Viết thành 1 đoạn văn, không cần ghi chú category.",
                chartType, chartData, startTime, endTime
        );

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        System.out.println(" Gửi request tới Gemini API...");

        ResponseEntity<Map> response = restTemplate.exchange(GEMINI_API_URL, HttpMethod.POST, request, Map.class);

        System.out.println(" ✅ Đã nhận phản hồi từ API!");
        System.out.println("Response body: " + response.getBody());

        return extractDescription(response.getBody());
    }

    private String extractDescription(Map responseBody) {
        try {
            if (responseBody == null || !responseBody.containsKey("candidates")) {
                return "Không thể tạo nhận xét.";
            }

            List<Map> candidates = (List<Map>) responseBody.get("candidates");
            if (candidates.isEmpty()) return "Không thể tạo nhận xét.";

            Map firstCandidate = candidates.get(0);
            if (!firstCandidate.containsKey("content")) return "Không thể tạo nhận xét.";

            Map contentMap = (Map) firstCandidate.get("content");
            if (!contentMap.containsKey("parts")) return "Không thể tạo nhận xét.";

            List<Map> parts = (List<Map>) contentMap.get("parts");
            if (parts.isEmpty()) return "Không thể tạo nhận xét.";

            return (String) parts.get(0).getOrDefault("text", "Không thể tạo nhận xét.");

        } catch (Exception e) {
            System.out.println("❌ Lỗi khi trích xuất mô tả: " + e.getMessage());
            return "Không thể tạo nhận xét.";
        }
    }
}
