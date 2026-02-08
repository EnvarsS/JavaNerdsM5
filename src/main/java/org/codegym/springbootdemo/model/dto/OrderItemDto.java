package org.codegym.springbootdemo.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderItemDto {

  @NotNull
  private Long productId;

  @NotNull
  @Positive
  private Integer quantity;
}
