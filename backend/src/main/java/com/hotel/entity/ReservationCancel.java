package com.hotel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("reservation_cancel")
public class ReservationCancel {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String cancelReason;

    private LocalDateTime cancelTime;

    private Long operatorId;

    private LocalDateTime createTime;
}
