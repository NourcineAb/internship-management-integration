package com.iit.internship.controller.web.support;

import com.iit.internship.dto.response.InternshipResponse;

/** An internship together with the display name of its student. */
public record InternshipRow(InternshipResponse internship, String studentName) {
}
