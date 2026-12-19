package org.gfg.SplitWiseApp.Settlement.controller;

import org.gfg.SplitWiseApp.Settlement.model.Settlement;
import org.gfg.SplitWiseApp.Settlement.request.SettlementRequest;
import org.gfg.SplitWiseApp.Settlement.service.SettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/settlements")
public class SettlementController {

    @Autowired
    SettlementService settlementService;

    // API to record a settlement in a group
    @PostMapping("/create")
    public ResponseEntity<Settlement> createSettlement(@RequestBody SettlementRequest settlementRequest){
        try {
            // Logic to create a settlement will go here
            if (settlementRequest != null){
                Settlement settlement = settlementService.createSettlement(settlementRequest);
                return ResponseEntity.ok(settlement);
            }else {
                return ResponseEntity.badRequest().build();
            }
        }
        catch (Exception ex){
            ex.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // api to get all settlements of a group
    @GetMapping("/groups/{groupId}/settlements")
    public ResponseEntity getAllSettlementsOfGroup(@PathVariable("groupId") String groupId){
        try {
            int id = Integer.parseInt(groupId);
           List<String> settlements = settlementService.getAllSettlementOfGroup(id);
              if (settlements!=null && settlements.size()>0) {
                 return new ResponseEntity(settlements, ResponseEntity.ok().build().getStatusCode());
              }
              else {
                 return new ResponseEntity("No settlements found for the group", ResponseEntity.notFound().build().getStatusCode());
              }
        }
        catch (Exception ex){
            ex.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }


    @GetMapping("/users/{userId}/settlements")
    public ResponseEntity getAllSettlementsOfUser(@PathVariable("userId") String userId){
        try {
            int id = Integer.parseInt(userId);
            List<String> settlements = settlementService.getAllSettlementOfUser(id);
            if (settlements!=null && settlements.size()>0) {
                return new ResponseEntity(settlements, ResponseEntity.ok().build().getStatusCode());
            }
            else {
                return new ResponseEntity("No settlements found for the user", ResponseEntity.notFound().build().getStatusCode());
            }
        }
        catch (Exception ex){
            ex.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
