package com.sivam.crackers.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "business_profile")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_name")
    private String businessName = "Sivam Crackers";

    private String tagline = "Sivakasi, TN";

    private String gstin = "33AABCS1234A1Z5";

    private String phone = "9876543210";

    private String address = "No. 42, Sivakasi Main Road, Sivakasi - 626123";

    @Column(name = "brand_color")
    private String brandColor = "#E8472A";

    @Column(name = "logo_icon")
    private String logoIcon = "✦";
}
