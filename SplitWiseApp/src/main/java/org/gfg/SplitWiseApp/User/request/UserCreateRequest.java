package org.gfg.SplitWiseApp.User.request;


import lombok.*;

@Data
@ToString
@Builder
@NoArgsConstructor // This annotation generates a constructor with no parameters
@AllArgsConstructor // This annotation generates a constructor with parameters for all fields
public class UserCreateRequest {

    String name;
    String email;
    String mobile;
}
