package org.katyshevtseva.fictionfusion.core.games.model;

import com.katyshevtseva.hibernate5.HasId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

//одна строка в таблице: когда последний раз были обновлены данные всех игр сразу
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "steam_sync")
public class SteamSync implements HasId {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.TIMESTAMP)
    private Date lastSyncDate;
}
