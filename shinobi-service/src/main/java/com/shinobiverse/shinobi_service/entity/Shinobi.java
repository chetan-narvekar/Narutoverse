package com.shinobiverse.shinobi_service.entity;

import com.shinobiverse.shinobi_service.enums.ChakraNature;
import com.shinobiverse.shinobi_service.enums.NinjaRank;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "shinobis")
@Getter
@Setter
@NoArgsConstructor
public class Shinobi {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String village;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NinjaRank rank;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChakraNature chakraNature;

    @Column(length = 100)
    private String team;
}
