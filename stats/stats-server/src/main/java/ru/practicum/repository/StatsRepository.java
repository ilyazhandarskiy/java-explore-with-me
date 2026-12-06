package ru.practicum.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.model.Stat;
import ru.practicum.model.ViewStat;

import java.time.LocalDateTime;
import java.util.List;

public interface StatsRepository extends JpaRepository<Stat, Long> {

    @Query("""
            SELECT new ru.practicum.model.ViewStat(st.app, st.uri, COUNT(DISTINCT st.ip))
            FROM Stat AS st
            WHERE st.timestamp BETWEEN :start AND :end
            GROUP BY st.app, st.uri
            ORDER BY COUNT(DISTINCT st.ip) DESC
            """)
    List<ViewStat> findAllByTimestampBetweenStartAndEndWithUniqueIp(@Param("start") LocalDateTime start,
                                                                    @Param("end") LocalDateTime end);

    @Query("""
            SELECT new ru.practicum.model.ViewStat(st.app, st.uri, COUNT(st.ip))
            FROM Stat AS st
            WHERE st.timestamp BETWEEN :start AND :end
            GROUP BY st.app, st.uri
            ORDER BY COUNT(st.ip) DESC
            """)
    List<ViewStat> findAllByTimestampBetweenStartAndEndWhereIpNotUnique(@Param("start") LocalDateTime start,
                                                                        @Param("end") LocalDateTime end);

    @Query("""
            SELECT new ru.practicum.model.ViewStat(st.app, st.uri, COUNT(DISTINCT st.ip))
            FROM Stat AS st
            WHERE st.timestamp BETWEEN :start AND :end AND st.uri IN :uris
            GROUP BY st.app, st.uri
            ORDER BY COUNT(DISTINCT st.ip) DESC
            """)
    List<ViewStat> findAllByTimestampBetweenStartAndEndWithUrisUniqueIp(@Param("start") LocalDateTime start,
                                                                        @Param("end") LocalDateTime end,
                                                                        @Param("uris") List<String> uris);

    @Query("""
            SELECT new ru.practicum.model.ViewStat(st.app, st.uri, COUNT(st.ip))
            FROM Stat AS st
            WHERE st.timestamp BETWEEN :start AND :end AND st.uri IN :uris
            GROUP BY st.app, st.uri
            ORDER BY COUNT(st.ip) DESC
            """)
    List<ViewStat> findAllByTimestampBetweenStartAndEndWithUrisIpNotUnique(@Param("start") LocalDateTime start,
                                                                           @Param("end") LocalDateTime end,
                                                                           @Param("uris") List<String> uris);

}
