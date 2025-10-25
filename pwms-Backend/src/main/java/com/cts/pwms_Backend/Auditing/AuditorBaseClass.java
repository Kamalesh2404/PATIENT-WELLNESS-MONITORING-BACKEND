package com.cts.pwms_Backend.Auditing;


import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Data
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditorBaseClass {
    @CreatedDate
    private LocalDateTime createDate;
    //we need to trace who is modifying/creating for that we need to know who is logged in..
    //look into AuditorAware interface.have to implement
}
