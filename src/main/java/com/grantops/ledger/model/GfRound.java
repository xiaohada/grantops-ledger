package com.grantops.ledger.model;

import com.project.common.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "gf_round")
@Data
public class GfRound extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String TABLE_ALIAS = "Funding round";

    private String roundCode;
    private String roundName;
    private String chain;
    private String mechanism;
    private BigDecimal matchingPool;
    private String currency;
    private Date startTime;
    private Date endTime;
    private String status;
    private Long sourceId;
    private String remark;
}
