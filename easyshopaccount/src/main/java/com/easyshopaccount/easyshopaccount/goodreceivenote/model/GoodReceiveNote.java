package com.easyshopaccount.easyshopaccount.goodreceivenote.model;

import com.easyshopaccount.easyshopaccount.goodreceivenotedetails.model.GrnDetails;
import com.easyshopaccount.easyshopaccount.vendor.model.VendorInfo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GoodReceiveNote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String GRNNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_info_id",referencedColumnName = "id")
    private VendorInfo vendorInfo;
    @OneToMany(cascade = CascadeType.ALL,orphanRemoval = true,fetch = FetchType.LAZY)
    @JoinColumn(name = "good_receive_note_id")
    private List<GrnDetails> grnDetailsList;
    private BigDecimal totalAmount;
    private LocalDate date;
}
