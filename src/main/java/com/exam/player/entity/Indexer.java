package com.exam.player.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "indexer")
public class Indexer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "index_id")
    private Integer index_id;

    private String name;

    @Column(name = "valueMin")
    private Float valueMin;

    @Column(name = "valueMax")
    private Float valueMax;


    public Integer getIndex_id() { return index_id; }
    public void setIndex_id(Integer index_id) { this.index_id = index_id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Float getValueMin() { return valueMin; }
    public void setValueMin(Float valueMin) { this.valueMin = valueMin; }

    public Float getValueMax() { return valueMax; }
    public void setValueMax(Float valueMax) { this.valueMax = valueMax; }
}