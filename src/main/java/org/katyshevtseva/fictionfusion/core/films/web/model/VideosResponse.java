package org.katyshevtseva.fictionfusion.core.films.web.model;

import lombok.Data;

import java.util.List;

@Data
public class VideosResponse {
    private List<TrailerResponse> trailers;
}
