package com.apiforgesystem.apiforgesystem.apiendpoint.entity;


import com.apiforgesystem.apiforgesystem.api.entity.Api;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(name = "api_endpoints",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_api_method_path",
                columnNames = {"api_id", "http_method", "path_pattern"}))
@Entity
@Getter
@Setter
@NoArgsConstructor
public class ApiEndpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "api_id", nullable = false)
    private Api api;

    @Enumerated(EnumType.STRING)
    @Column(name = "http_method", nullable = false, length = 10)
    private HttpMethodType httpMethod;

    @Column(name = "path_pattern", nullable = false, length = 255)
    private String pathPattern;

    @Column(length = 255)
    private String description;



}
