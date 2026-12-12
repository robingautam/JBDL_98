package org.gfg.SplitWiseApp.Group.request;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class GroupUpdateRequest {

    String name;
    String description;
}
