package org.gfg.SplitWiseApp.Group.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupCreateResponse {

    int id;
    String name;
    String createdBy;
}
