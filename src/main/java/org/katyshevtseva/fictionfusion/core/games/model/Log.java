package org.katyshevtseva.fictionfusion.core.games.model;

import com.katyshevtseva.hibernate5.HasId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.text.SimpleDateFormat;
import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "game_log")
public class Log implements HasId {
    private static final String LAST_PLAYED_FORMAT = "dd.MM.yyyy";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    private SteamGame game;

    @Temporal(TemporalType.TIMESTAMP)
    private Date lastPlayed;

    private Integer playtimeMinutes;

    @Column(columnDefinition = "text")
    private String comment;

    public String getLastPlayedString() {
        return lastPlayed == null ? "—" : new SimpleDateFormat(LAST_PLAYED_FORMAT).format(lastPlayed);
    }

    public String getPlaytimeHoursString() {
        return playtimeMinutes == null ? "—" : String.valueOf(playtimeMinutes / 60);
    }
}
