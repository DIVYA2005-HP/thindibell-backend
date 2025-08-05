package com.excelr.fooddeliveryapp.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

@Entity
@Table(name="restaurants")
public class Restaurant {
	//private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	//@SequenceGenerator(name="restaurant_gen", sequenceName = "restaurant_seq", allocationSize = 1)
	private Long id;

	@Column(name="name", nullable=false)
	private String name;

	//@ManyToOne(fetch =FetchType.LAZY)
	@OneToOne
	@JoinColumn(name="ownerId")
	private User owner;

//	@Column(name="ownerName")
//	private User ownerName;

	@Column(nullable = false)
	private String location;

	@OneToMany(mappedBy = "restaurant", cascade=CascadeType.ALL, orphanRemoval = true)
	private List<MenuItem>menuItems;

	@OneToMany(mappedBy = "restaurant", cascade=CascadeType.ALL)
	private List<Reviews>reviews;

	@Column(columnDefinition = "TEXT")
	private String description;


}
