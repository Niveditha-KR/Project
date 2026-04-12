package com.cts.medichain.entity;

import jakarta.persistence.*;
import lombok.*;


import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;


@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String email;
    private String phone;
    private String password;
    private String role;   
    



 // ✅ Automatic timestamp when record is created
     @CreationTimestamp
     @Column(updatable = false)
     private LocalDateTime createdAt;

     // ✅ Automatic timestamp whenever record is updated
     @UpdateTimestamp
     private LocalDateTime updatedAt;


   

     private Boolean active;
     
     

}
