package com.iit.internship.dto.response;

import com.iit.internship.entity.InternshipLocation;
import com.iit.internship.entity.InternshipStatus;
import com.iit.internship.entity.InternshipType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** One internship result: scalar labels only, no entity or lazy proxy. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GlobalSearchInternshipHit {

    private Long id;

    private String title;

    private String studentName;

    private String companyName;

    private InternshipStatus status;

    private InternshipType type;

    private InternshipLocation location;
}
