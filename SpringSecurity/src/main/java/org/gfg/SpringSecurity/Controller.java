package org.gfg.SpringSecurity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class Controller {

    @Autowired
    UserService userService;

    @RequestMapping("/hello")
    public String hello(){
        System.out.println("Hello World");
        return "Hello World";
    }


    @PostMapping("/createUser")
    public ResponseEntity createUser(@RequestBody CreateUserRequest createUserRequest){
        userService.createUser(createUserRequest.getUsername(), createUserRequest.getPassword());
        return ResponseEntity.ok("User Created");
    }

    @GetMapping("/protectedResource")
    public String protectedResource(){
        return "This is a protected resource";
    }

    @GetMapping("/privateResource")
    public String privateResource(){
        return "This is a private resource";
    }

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody LoginRequest loginRequest){
        System.out.println("Login Request: " + loginRequest.getUsername() + " " + loginRequest.getPassword());
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        // Here you can implement your authentication logic,
        String response = userService.login(username,password);
        return ResponseEntity.ok(response);


    }
}
