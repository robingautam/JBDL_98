package org.gfg.SplitWiseApp.Group.service;

import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Group.repository.GroupRepository;
import org.gfg.SplitWiseApp.Group.response.GroupCreateResponse;
import org.gfg.SplitWiseApp.User.model.User;
import org.gfg.SplitWiseApp.User.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    GroupRepository groupRepository;

    // method to create group
    public GroupCreateResponse createGroup(String name, String description, String createdBy) {
        Group group = new Group();
        group.setName(name);
        group.setDescription(description);

        GroupCreateResponse response = null;
        try {
            // check if user is valid
          User user = userRepository.findByEmail(createdBy);
          if (user!=null){
              // we can create group
              group.setCreatedBy(user);
             Group dbGroup = groupRepository.save(group);
             if (dbGroup!=null){
                 response = new GroupCreateResponse();
                 response.setName(dbGroup.getName());
                 response.setCreatedBy(dbGroup.getCreatedBy().getName());
                 return response;
             }else {
                 return null;
             }
          }else {
              // we cannot create group because user is not valid
              return null;
          }
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }


    // method to get group by id
    public Group getGroupById(int groupId) {
        Group group = null;
        try {
            group = groupRepository.findById(groupId).orElse(null);
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
        return group;
    }

    // method to find all groups
    public List<Group> getAllGroups() {
        List<Group> groups = null;
        try {
            groups = groupRepository.findAll();
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
        return groups;
    }

    // update the group by id
    public Group updateGroupById(int id, String name, String description){
        Group group = null;
        try {
            // check if the group with the given id is present in the database or not.
           group = groupRepository.findById(id).orElse(null);
           if (group!=null){
               // we can update the group
               int result = groupRepository.updateGroupById(id, name, description);
               if (result==1){
                   group = groupRepository.findById(id).orElse(null);
                   return group;
               }else {
                   return null;
               }
           }else {
               return null;
           }
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
