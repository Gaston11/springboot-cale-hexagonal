
package com.cale.demo.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/admin/test")
    public String admin() {
        return "admin";
    }

    @GetMapping("/post/test")
    public String post() {
        return "post";
    }

    @GetMapping("/auth/test")
    public String auth() {
        return "auth";
    }
}
