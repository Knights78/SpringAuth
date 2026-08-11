//when we talk about request folder from this request data is sent means the object is sent to the controller to the service layer 
package org.example.request;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;    

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefreshTokenRequest {
    private String refreshToken;
}
