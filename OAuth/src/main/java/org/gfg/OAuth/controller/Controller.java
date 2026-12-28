package org.gfg.OAuth.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class Controller {


    @GetMapping("/home")
    public String home() {
        return "This is Home Page";
    }

    @GetMapping("/get/data")
    public String getData(@AuthenticationPrincipal OAuth2User oAuth2User) {
       Map<String,Object> attributes = oAuth2User.getAttributes();
       for (Map.Entry<String,Object> entry: attributes.entrySet()){
           System.out.println(entry.getKey() + " : " + entry.getValue());
       }
        return "This is Data Page";
    }
}
