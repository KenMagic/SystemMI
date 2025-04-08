package pjto.SystemMI.util;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public class RequestUtil {
    //TODO: fix this
    public static String getBaseUrl() {
//        return ServletUriComponentsBuilder.fromCurrentContextPath()
//                .replacePath(null).replaceQuery(null).fragment(null).build().toUriString();
        return "http://localhost:9090";
    }
}