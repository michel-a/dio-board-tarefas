package com.malves.persistence.dao;

import com.malves.dto.CardDetailsDTO;
import com.malves.persistence.converter.OffsetDateTimeConverter;
import com.malves.persistence.entity.CardEntity;
import com.mysql.cj.jdbc.StatementImpl;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

@AllArgsConstructor
public class CardDAO {

    private Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException {
        String sql = "INSERT INTO CARDS (title, description, board_column_id) VALUES (?, ?, ?);";
        try(PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setString(i ++, entity.getTitle());
            statement.setString(i ++, entity.getDescription());
            statement.setLong(i, entity.getBoardColumn().getId());
            statement.execute();
            if (statement instanceof StatementImpl impl) {
                entity.setId(impl.getLastInsertID());
            }
        }
        return entity;
    }

    public void moveToColumn(final long cardId, final long columnId) throws SQLException {
        String sql = "UPDATE CARDS SET board_column_id = ? WHERE id = ?;";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setLong(i ++, cardId);
            statement.setLong(i, cardId);
            statement.execute();
        }
    }

    public Optional<CardDetailsDTO> findById(final Long id) throws SQLException {
        String sql = """
            SELECT c.id,
                c.title,
                c.description,
                b.blockedt_at,
                b.block_reason,
                c.board_column_id,
                bc.name,
                (SELECT
                    COUNT(sub_b.id)
                    FROM BLOCKS sub_b
                    WHERE sub_b.id = c.id
                ) blocks_amount
            FROM CARDS c
            LEFT JOIN BLOCKS b
                ON c.id = b.card_id
                AND b.unblocked_at IS NULL
            INNER JOIN BOARDS_COLUMNS bc
                ON bc.id = c.board_column_id
            WHERE c.id = ?;
        """;
        try(PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeQuery();
            ResultSet resultSet = statement.getResultSet();
            if (resultSet.next()) {
                CardDetailsDTO dto = new CardDetailsDTO(
                        resultSet.getLong("c.id"),
                        resultSet.getString("c.title"),
                        resultSet.getString("c.description"),
                        Objects.nonNull(resultSet.getString("b.block_reason")),
                        OffsetDateTimeConverter.toOffsetDateTime(resultSet.getTimestamp("b.blocked_at")),
                        resultSet.getString("b.block_reason"),
                        resultSet.getInt("blocks_amount"),
                        resultSet.getLong("c.board_column_id"),
                        resultSet.getString("bc.name")
                );
                return Optional.of(dto);
            }
        }
        return Optional.empty();
    }
}
