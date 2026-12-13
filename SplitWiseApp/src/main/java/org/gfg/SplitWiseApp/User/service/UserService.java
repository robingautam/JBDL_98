package org.gfg.SplitWiseApp.User.service;

import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Group.model.GroupMember;
import org.gfg.SplitWiseApp.Group.repository.GroupMemberRepository;
import org.gfg.SplitWiseApp.User.model.User;
import org.gfg.SplitWiseApp.User.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    GroupMemberRepository groupMemberRepository;

    // create method to add user
    public int addUser(String name, String email, String phone) {
        // logic to add user
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setMobile(phone);
        int result = 0;
        try {
           User dbUser = userRepository.save(user);
           if (dbUser != null) {
                result = 1;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
        return result;
    }

    // create method to get user by id
    public User getUserById(int userId) {
        User user = null;
        try {
            user = userRepository.findById(userId).orElse(null);
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
        return user;
    }

    public List<User> getAllUsers(){
        List<User> users = null;
        try {
            users = userRepository.findAll();
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
        return users;
    }

    public int updateUser(int id, String name, String email, String mobile){
        int result = 0;
        try {
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setMobile(mobile);
            // It will check if the user with the given id is present in the database or not.
            // If not present then it will return 0.
            // If present then it will update the user and return 1.
            if (!userRepository.findById(id).isPresent()){
                return 0;
            }
           result = userRepository.updateUserById(id, name, email, mobile);
           return result;
        }
        catch (Exception e){
            e.printStackTrace();
            return 0;
        }
    }

    // fetch group by user
    public List<Group> fetchGroupByUser(String email){
        List<Group> group = null;
        try {
          User user =  userRepository.findByEmail(email);
          if (user!=null){
            // user is valid and ready to fetch the group
             List<GroupMember> groupMembers = groupMemberRepository.findGroupsByUserId(user);
             if (groupMembers!=null && groupMembers.size()!=0){
                 group = new ArrayList<>();
                 for (GroupMember member: groupMembers){
                     group.add(member.getGroupId());
                 }
             }else {
                 return group;
             }
          }
        }
        catch (Exception e){
            e.printStackTrace();
            return null;
        }
        return group;
    }
}
