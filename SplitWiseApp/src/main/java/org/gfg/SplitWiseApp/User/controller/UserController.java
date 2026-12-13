package org.gfg.SplitWiseApp.User.controller;


import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.User.model.User;
import org.gfg.SplitWiseApp.User.request.UserCreateRequest;
import org.gfg.SplitWiseApp.User.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    UserService userService;

    // Create a new user
    @PostMapping("/create")
    public ResponseEntity createUser(@RequestBody UserCreateRequest userCreateRequest){
        if (userCreateRequest != null){
            // Call the service to create user and get the result
            int result = userService.addUser(userCreateRequest.getName(), userCreateRequest.getEmail(), userCreateRequest.getMobile());
            if (result == 1) {
                return new ResponseEntity("ACCEPTED",HttpStatus.CREATED);
            } else {
                return new ResponseEntity("INTERNAL_SERVER_ERROR",HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }else {
            return new ResponseEntity(HttpStatus.BAD_REQUEST);
        }
    }

    // Create api to get user by id
    @GetMapping("/get/{userId}")
    public ResponseEntity getUserById(@PathVariable("userId") String userId){
        try {
            // Call the service to get user by id and get the result
            int id = Integer.parseInt(userId);
            User user = userService.getUserById(id);
            if (user != null) {
                return new ResponseEntity(user, HttpStatus.OK);
            } else {
                return new ResponseEntity("User not found", HttpStatus.NOT_FOUND);
            }
        }
        catch (Exception e){
            return new ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // create api to get all users
    @GetMapping("/get")
    public ResponseEntity getAllUsers(){
        try {
          List<User> userList = userService.getAllUsers();
          if (userList != null && !userList.isEmpty()) {
             return new ResponseEntity(userList, HttpStatus.OK);
            } else {
             return new ResponseEntity("No users found", HttpStatus.NOT_FOUND);
          }
        }
        catch (Exception e){
            return new ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // api to update user by id
    @PutMapping("/update/{userId}")
    public ResponseEntity updateUserById(@PathVariable("userId") String userId,
                                         @RequestBody UserCreateRequest userCreateRequest){
         try {
             int id = Integer.parseInt(userId);
             String name = userCreateRequest.getName();
             String email = userCreateRequest.getEmail();
             String mobile = userCreateRequest.getMobile();
             int result = userService.updateUser(id, name, email, mobile);
             if (result == 1) {
                 return new ResponseEntity("User updated successfully", HttpStatus.OK);
             } else {
                 return new ResponseEntity("User not found", HttpStatus.NOT_FOUND);
             }
         }
         catch (Exception e){
             return new ResponseEntity(HttpStatus.INTERNAL_SERVER_ERROR);
         }
    }


    // api to list the groups of a user
    @GetMapping("/{userId}/groups")
    public ResponseEntity getGroupByUserId(@PathVariable("userId") String userId){
        try {
          List<Group> groups = userService.fetchGroupByUser(userId);
          if (groups!=null && !groups.isEmpty()){
              return new ResponseEntity(groups, HttpStatus.OK);
          }else {
                return new ResponseEntity("No groups found for the user", HttpStatus.NOT_FOUND);
          }
        }
        catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }

    }
}
