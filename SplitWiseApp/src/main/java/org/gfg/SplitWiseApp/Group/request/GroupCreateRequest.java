package org.gfg.SplitWiseApp.Group.request;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class GroupCreateRequest {

    String name;
    String description;
    String createdBy;
}
