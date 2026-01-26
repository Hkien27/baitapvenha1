package com.example.lab2.Controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("hello")
    public String XinChao(){
        return "xin Chao";
    }

}
