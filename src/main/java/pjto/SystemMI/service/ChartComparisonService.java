package pjto.SystemMI.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class ChartComparisonService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=AIzaSyDkCrLNem8JiVTCjVXykAoVrEETXyRQjTM";

    public String compareCharts(Map<String, Object> requestData1, Map<String, Object> requestData2) {
        System.out.println("🔹 Bắt đầu hàm compareCharts");

        // Extract chart types and data
        String chartType1 = (String) requestData1.get("chartType");
        String chartData1 = requestData1.get("chartData").toString();
        String startTime1 = String.valueOf(requestData1.get("startTime"));
        String endTime1 = String.valueOf(requestData1.get("endTime"));

        String chartType2 = (String) requestData2.get("chartType");
        String chartData2 = requestData2.get("chartData").toString();
        String startTime2 = String.valueOf(requestData2.get("startTime"));
        String endTime2 = String.valueOf(requestData2.get("endTime"));

        System.out.println("  Biểu đồ 1: " + chartType1 + " - Dữ liệu: " + chartData1);
        System.out.println("  Biểu đồ 2: " + chartType2 + " - Dữ liệu: " + chartData2);

        System.out.println(" 📝 Gọi API AI để lấy mô tả so sánh...");

        // Create AI prompt for comparison
        String prompt = String.format(
                "Dưới đây là hai biểu đồ từ IMS:\n" +
                        "Biểu đồ %s: %s\n Thời gian từ %s đến %s" +
                        "Biểu đồ %s: %s\n Thời gian từ %s đến %s" +
                        "Hãy so sánh hai biểu đồ này, nêu rõ điểm khác biệt và nhận xét ngắn gọn dưới 200 chữ.Viết thành 1 đoạn văn, không cần ghi chú category.",
                chartType1, chartData1,startTime1,endTime1 ,chartType2, chartData2,startTime2,endTime2
        );

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        System.out.println(" Gửi request tới Gemini API...");

        ResponseEntity<Map> response = restTemplate.exchange(GEMINI_API_URL, HttpMethod.POST, request, Map.class);

        System.out.println(" Đã nhận phản hồi từ API!");
        System.out.println("Response body: " + response.getBody());

        return extractComparison(response.getBody()); // Trích xuất mô tả so sánh chính xác
    }

    private String extractComparison(Map responseBody) {
        try {
            if (responseBody == null || !responseBody.containsKey("candidates")) {
                return "Không thể tạo so sánh.";
            }

            List<Map> candidates = (List<Map>) responseBody.get("candidates");
            if (candidates.isEmpty()) return "Không thể tạo so sánh.";

            Map firstCandidate = candidates.get(0);
            if (!firstCandidate.containsKey("content")) return "Không thể tạo so sánh.";

            Map contentMap = (Map) firstCandidate.get("content");
            if (!contentMap.containsKey("parts")) return "Không thể tạo so sánh.";

            List<Map> parts = (List<Map>) contentMap.get("parts");
            if (parts.isEmpty()) return "Không thể tạo so sánh.";

            return (String) parts.get(0).getOrDefault("text", "Không thể tạo so sánh.");

        } catch (Exception e) {
            System.out.println("❌ Lỗi khi trích xuất so sánh: " + e.getMessage());
            return "Không thể tạo so sánh.";
        }
    }
}
