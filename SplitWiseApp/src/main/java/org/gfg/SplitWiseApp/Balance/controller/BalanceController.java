package org.gfg.SplitWiseApp.Balance.controller;

import org.gfg.SplitWiseApp.Balance.model.UserBalance;
import org.gfg.SplitWiseApp.Balance.service.BalanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/balances")
public class BalanceController {

    // create api to get all user balances of a group

    @Autowired
    BalanceService balanceService;

    @GetMapping("/groups/{groupId}/balances")
    public ResponseEntity getAllUserBalancesOfGroup(@PathVariable("groupId") String groupId){
        try {
            int id = Integer.parseInt(groupId);
            // Logic to get all user balances of a group will go here
           List<UserBalance> userBalanceList = balanceService.getAllUserBalancesOfGroup(id);
           if (userBalanceList!=null && userBalanceList.size()>0) {
                return new ResponseEntity(userBalanceList, ResponseEntity.ok().build().getStatusCode());
           }
           else {
                return new ResponseEntity("No balances found for the group", ResponseEntity.notFound().build().getStatusCode());
           }
        }
        catch (Exception ex){
            ex.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // create api to get balance of a user in a group
   @GetMapping("/groups/{groupId}/users/{userId}/balance")
    public ResponseEntity getUserBalanceInGroup(@PathVariable("groupId") String groupId, @PathVariable("userId") String userId){
        try {
            int gId = Integer.parseInt(groupId);
            int uId = Integer.parseInt(userId);
            // Logic to get balance of a user in a group will go here
            UserBalance userBalance = balanceService.getUserBalanceInGroup(gId, uId);
            if (userBalance != null) {
                return new ResponseEntity(userBalance, ResponseEntity.ok().build().getStatusCode());
            } else {
                return new ResponseEntity("No balance found for the user in the group", ResponseEntity.notFound().build().getStatusCode());
            }
        }
        catch (Exception ex){
            ex.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
