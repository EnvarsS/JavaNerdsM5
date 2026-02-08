package org.codegym.springbootdemo.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GeneralUserInfoDto {
  private String firstName;
  private String lastName;
}
