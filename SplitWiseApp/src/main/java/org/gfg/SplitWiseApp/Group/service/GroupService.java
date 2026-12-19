package org.gfg.SplitWiseApp.Group.service;

import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Group.model.GroupMember;
import org.gfg.SplitWiseApp.Group.repository.GroupMemberRepository;
import org.gfg.SplitWiseApp.Group.repository.GroupRepository;
import org.gfg.SplitWiseApp.Group.response.GroupCreateResponse;
import org.gfg.SplitWiseApp.User.model.User;
import org.gfg.SplitWiseApp.User.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GroupService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    GroupRepository groupRepository;

    @Autowired
    GroupMemberRepository groupMemberRepository;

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
                 response.setId(dbGroup.getId());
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

    // Add member to group
    public int addMemberToGroup(int group, String email) {
        int result = 0;
        try {
            // Check if the user id is valid or not
          User user =  userRepository.findByEmail(email);
          Group dbGroup = groupRepository.findById(group).orElse(null);

          if (user !=null && dbGroup!=null){
              // we can add member to group
              GroupMember groupMember = new GroupMember();
              groupMember.setGroupId(dbGroup);
              groupMember.setUserId(user);
              result = groupMemberRepository.save(groupMember) != null ? 1 : 0;
              return result;
          }else {
              return 0;
          }
        }
        catch (Exception e){
            e.printStackTrace();
            return 0;
        }
    }

    // List all members of a group
    public List<String> getAllMembersOfGroup(int groupId){
        List<String> groupMembers = null;
        try {
            Group group = groupRepository.findById(groupId).orElse(null);
            List<GroupMember> users = groupMemberRepository.findUsersByGroupId(group);
            if (users != null && !users.isEmpty()){
                groupMembers = new ArrayList<>();
                for (GroupMember groupMember: users){
                    groupMembers.add(groupMember.getUserId().getName());
                }
            }
            return groupMembers;
        }
        catch (Exception e){
            e.printStackTrace();
            return groupMembers;
        }
    }

    // delete member from group
    public int deleteMemberFromGroup(int groupId, String email){
        try {
            User user =  userRepository.findByEmail(email);
            Group dbGroup = groupRepository.findById(groupId).orElse(null);

            if (user !=null && dbGroup!=null){
                // we can delete member from group
               return groupMemberRepository.deleteGroupByGroupIdAndUserId(dbGroup,user);
            }else {
                return 0;
            }
        }
        catch (Exception e){
            e.printStackTrace();
            return 0;
        }
    }
}
