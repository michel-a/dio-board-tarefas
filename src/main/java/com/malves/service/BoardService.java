package com.malves.service;

import com.malves.persistence.dao.BoardColumnDAO;
import com.malves.persistence.dao.BoardDAO;
import com.malves.persistence.entity.BoardColumnEntity;
import com.malves.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Stream;

@AllArgsConstructor
public class BoardService {

    private final Connection connection;

    public BoardEntity insert(BoardEntity entity) throws SQLException {
        BoardDAO dao = new BoardDAO(connection);
        BoardColumnDAO boardColumnDAO = new BoardColumnDAO(connection);

        try {
            dao.insert(entity);
            List<BoardColumnEntity> columns = entity.getBoardColumns().stream().map(c -> {
                c.setBoard(entity);
                return c;
            }).toList();
            for (BoardColumnEntity column : columns) {
                boardColumnDAO.insert(column);
            }
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            if (connection != null) {
                connection.close();
            }
        }
        return entity;
    }

    public boolean delete(final Long id) throws SQLException {
        BoardDAO dao = new BoardDAO(connection);
        try {
            if (!dao.exists(id)) {
                return false;
            }
            dao.delete(id);
            connection.commit();
            return true;
        } catch(SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            if (connection != null) {
                connection.close();
            }
        }
    }
}
