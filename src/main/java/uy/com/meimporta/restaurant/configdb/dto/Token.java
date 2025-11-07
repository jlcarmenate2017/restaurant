package uy.com.meimporta.restaurant.configdb.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Token {
  private String token;
  @JsonFormat(shape = JsonFormat.Shape.STRING)
  private Date issuedAt;
  @JsonFormat(shape = JsonFormat.Shape.STRING)
  private Date expiresAt;
}
