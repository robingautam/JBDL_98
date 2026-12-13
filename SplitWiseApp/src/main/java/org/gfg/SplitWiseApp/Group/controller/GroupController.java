package org.gfg.SplitWiseApp.Group.controller;


import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Group.request.GroupCreateRequest;
import org.gfg.SplitWiseApp.Group.request.GroupUpdateRequest;
import org.gfg.SplitWiseApp.Group.response.GroupCreateResponse;
import org.gfg.SplitWiseApp.Group.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Autowired
    GroupService groupService;

    // API to create a group
    @PostMapping("/create")
    public ResponseEntity createGroup(@RequestBody GroupCreateRequest groupCreateRequest){
        try {
            if (groupCreateRequest != null){
                String name = groupCreateRequest.getName();
                String description = groupCreateRequest.getDescription();
                String createdBy = groupCreateRequest.getCreatedBy();
                GroupCreateResponse response = groupService.createGroup(name, description, createdBy);
                if (response != null){
                    return new ResponseEntity(response, ResponseEntity.ok().build().getStatusCode());
                }else {
                    return ResponseEntity.internalServerError().build();
                }
            }else {
                return ResponseEntity.badRequest().build();
            }
        }
        catch (Exception e){
            return ResponseEntity.internalServerError().build();
        }
    }

    // API to get group by id
    @GetMapping("/get/{groupId}")
    public ResponseEntity getGroupById(@PathVariable("groupId") String groupId){
        try {
            int id = Integer.parseInt(groupId);
            Group group = groupService.getGroupById(id);
            if (group!=null){
                return new ResponseEntity(group, HttpStatus.OK);
            }else {
                return new ResponseEntity(HttpStatus.NOT_FOUND);
            }
        }
        catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/get")
    public ResponseEntity getAllGroups(){
        try {
          List<Group> groups = groupService.getAllGroups();
          if (groups != null && !groups.isEmpty()) {
              return new ResponseEntity(groups, HttpStatus.OK);
          } else {
              return new ResponseEntity(HttpStatus.NOT_FOUND);
          }
        }
        catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }


    @PutMapping("/update/{groupId}")
    public ResponseEntity updateGroupById(@PathVariable("groupId") String groupId, @RequestBody GroupUpdateRequest groupUpdateRequest){
        try {
            int id = Integer.parseInt(groupId);
            if (groupUpdateRequest!=null){
                Group updatedGroup = groupService.updateGroupById(id, groupUpdateRequest.getName(), groupUpdateRequest.getDescription());
                if (updatedGroup != null){
                    return new ResponseEntity(updatedGroup, HttpStatus.OK);
                }else {
                    return new ResponseEntity("Group not found",HttpStatus.NOT_FOUND);
                }
            }else {
                return new ResponseEntity(HttpStatus.BAD_REQUEST);
            }
        }
        catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // API to add members to a group
    @PostMapping("/{groupId}/members")
    public ResponseEntity addMemberToGroup(@PathVariable("groupId") String groupId, @RequestBody String email){
       try {
           int groupIdInt = Integer.parseInt(groupId);
           int added = groupService.addMemberToGroup(groupIdInt,email);
           if (added==1){
               return new ResponseEntity("Member added successfully", HttpStatus.OK);
           }else {
               return new ResponseEntity("Failed to add member", HttpStatus.BAD_REQUEST);
           }
       }
       catch (Exception e){
           e.printStackTrace();
           return ResponseEntity.internalServerError().build();
       }
    }

    // List all members of a group
    @GetMapping("/{groupId}/members")
    public ResponseEntity getAllMemberGroup(@PathVariable("groupId") String groupId){
        try {
            int id = Integer.parseInt(groupId);
            List<String> members = groupService.getAllMembersOfGroup(id);
            if (members != null && !members.isEmpty()) {
                return new ResponseEntity(members, HttpStatus.OK);
            } else {
                return new ResponseEntity("No members found", HttpStatus.NOT_FOUND);
                }
        }
        catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // API to remove a member from a group
    @DeleteMapping("/{groupId}/members/{email}")
    public ResponseEntity removeMemberFromGroup(@PathVariable("groupId") String groupId, @PathVariable("email") String email){
         try {
             int groupIdInt = Integer.parseInt(groupId);
             groupService.deleteMemberFromGroup(groupIdInt,email);
             return new ResponseEntity("Member removed successfully", HttpStatus.OK);
         }
         catch (Exception e){
             e.printStackTrace();
             return ResponseEntity.internalServerError().build();
         }
    }



}
