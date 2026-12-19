package org.gfg.SplitWiseApp.Settlement.service;

import org.gfg.SplitWiseApp.Group.model.Group;
import org.gfg.SplitWiseApp.Group.repository.GroupRepository;
import org.gfg.SplitWiseApp.Settlement.model.Settlement;
import org.gfg.SplitWiseApp.Settlement.repository.SettlementRepository;
import org.gfg.SplitWiseApp.Settlement.request.SettlementRequest;
import org.gfg.SplitWiseApp.User.model.User;
import org.gfg.SplitWiseApp.User.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SettlementService {

    @Autowired
    GroupRepository groupRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    SettlementRepository settlementRepository;

    public Settlement createSettlement(SettlementRequest settlementRequest) {
        // Logic to create settlement for a group will go here
       try {
           int userId = settlementRequest.getPaidBy();
           int groupId = settlementRequest.getGroupId();
           double paidAmount = settlementRequest.getAmount();

           Settlement settlement = new Settlement();
           Group group = groupRepository.findById(groupId).orElse(null);
           User user = userRepository.findById(userId).orElse(null);
           if (group != null && user != null) {
               settlement.setAmount(paidAmount);
               settlement.setGroupId(group);
               settlement.setUserId(user);

              Settlement saved = settlementRepository.save(settlement);
              return saved;
           }else {
                return null;
           }
       }
       catch (Exception ex){
           ex.printStackTrace();
       }
        return null;
    }


    public List<String> getAllSettlementOfGroup(int groupId){
        List<String> messages = new ArrayList<>();
        try {
            Group group = groupRepository.findById(groupId).orElse(null);
            List<Settlement> settlements = settlementRepository.findByGroupId(group);

            for (Settlement settlement : settlements){
                String message = settlement.getUserId().getName() + " has settled " + settlement.getAmount() + " in group " + settlement.getGroupId().getName();
                System.out.println(message);
                messages.add(message);
            }

        }
        catch (Exception e){
            e.printStackTrace();
        }
        return messages;
    }

    public List<String> getAllSettlementOfUser(int userId){
        List<String> messages = new ArrayList<>();
        try {
            User user = userRepository.findById(userId).orElse(null);
            List<Settlement> settlements = settlementRepository.findByUserId(user);

            for (Settlement settlement : settlements){
                String message = settlement.getUserId().getName() + " has settled " + settlement.getAmount() + " in group " + settlement.getGroupId().getName();
                System.out.println(message);
                messages.add(message);
            }

        }
        catch (Exception e){
            e.printStackTrace();
        }
        return messages;
    }
}
