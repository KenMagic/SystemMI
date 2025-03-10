package pjto.SystemMI.util;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public class RequestUtil {
//    public static String getBaseUrl(HttpServletRequest req) {
//        return req.getScheme() + "://"
//                + req.getServerName()
//                + ":" + req.getServerPort()
//                + req.getContextPath();
//    }

    public static String getBaseUrl() {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .replacePath(null).replaceQuery(null).fragment(null).build().toUriString();
    }
}