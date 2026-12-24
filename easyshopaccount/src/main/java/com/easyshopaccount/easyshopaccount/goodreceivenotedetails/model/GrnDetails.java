package com.easyshopaccount.easyshopaccount.goodreceivenotedetails.model;

import com.easyshopaccount.easyshopaccount.goodreceivenote.model.GoodReceiveNote;
import com.easyshopaccount.easyshopaccount.product.model.ProductInfo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GrnDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String grnNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_info_id")
    private ProductInfo productInfo;
    private double quantity;
    private BigDecimal price;
   /* @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "good_receive_note_id")
    private GoodReceiveNote goodReceiveNote;*/
}
