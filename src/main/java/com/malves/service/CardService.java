package com.malves.service;

import com.malves.dto.BoardColumnInfoDTO;
import com.malves.dto.CardDetailsDTO;
import com.malves.exception.CardBlockedException;
import com.malves.exception.CardFinishedException;
import com.malves.exception.EntityNotFoundException;
import com.malves.persistence.dao.BlockDAO;
import com.malves.persistence.dao.CardDAO;
import com.malves.persistence.entity.BoardColumnKindEnum;
import com.malves.persistence.entity.CardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
public class CardService {

    private final Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException {
        try {
            CardDAO dao = new CardDAO(connection);
            dao.insert(entity);
            connection.commit();
            return entity;
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void moveToNextColumn(final Long cardId, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        try {
            CardDAO dao = new CardDAO(connection);
            Optional<CardDetailsDTO> optional = dao.findById(cardId);
            CardDetailsDTO dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado.".formatted(cardId))
            );
            if (dto.blocked()) {
                String message = "O card %s está bloqueado, é ncessário desbloqueá-lo para mover.".formatted(cardId);
                throw new CardBlockedException(message);
            }
            BoardColumnInfoDTO currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board."));
            if (currentColumn.kind().equals(BoardColumnKindEnum.FINAL)) {
                throw new CardFinishedException("O card já foi finalizado");
            }
            BoardColumnInfoDTO nextColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst().orElseThrow(() -> new IllegalStateException("O card está cancelado."));
            dao.moveToColumn(nextColumn.id(), cardId);
            connection.commit();
        } catch(SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void cancel(final Long cardId, final Long cancelColumnId, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        try {
            CardDAO dao = new CardDAO(connection);
            Optional<CardDetailsDTO> optional = dao.findById(cardId);
            CardDetailsDTO dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado.".formatted(cardId))
            );

            if (dto.blocked()) {
                String message = "O card %s está bloqueado, é necessário desbloqueá-lo para mover.".formatted(dto.id());
                throw new CardBlockedException(message);
            }

            BoardColumnInfoDTO currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board."));

            if (currentColumn.kind().equals(BoardColumnKindEnum.FINAL)) {
                throw new CardFinishedException("O card já foi finalizado.");
            }

            boardColumnsInfo.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst().orElseThrow(() -> new IllegalStateException("O card está cancelado."));

            dao.moveToColumn(cancelColumnId, cardId);
            connection.commit();
        } catch(SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    private void checkIfCanBeMoved(final CardDetailsDTO dto, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        if (dto.blocked()) {
            String message = "O card %s está bloqueado, é necessário desbloqueá-lo para mover.".formatted(dto.id());
            throw new CardBlockedException(message);
        }
        BoardColumnInfoDTO currentColumn = boardColumnsInfo.stream()
                .filter(bc -> bc.id().equals(dto.columnId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro board."));
        if (currentColumn.kind().equals(BoardColumnKindEnum.FINAL)) {
            throw new CardFinishedException("O card já foi finalizado.");
        }

    }

    public void block(final Long id, final String reason, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        try {
            CardDAO dao = new CardDAO(connection);
            Optional<CardDetailsDTO> optional = dao.findById(id);
            CardDetailsDTO dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado.".formatted(id))
            );
            if (dto.blocked()) {
                String message = "O card %s já está bloqueado.".formatted(dto.id());
                throw new CardBlockedException(message);
            }
            BoardColumnInfoDTO currentColumn = boardColumnsInfo.stream()
                            .filter(bc -> bc.id().equals(dto.columnId()))
                            .findFirst()
                            .orElseThrow();
            if (currentColumn.kind().equals(BoardColumnKindEnum.FINAL) || currentColumn.kind().equals(BoardColumnKindEnum.CANCEL)) {
                String message = "O card está em uma colunda do tipo %s e não pode ser bloqueado.".formatted(currentColumn.kind());
                throw new IllegalStateException(message);
            }
            BlockDAO blockDAO = new BlockDAO(connection);
            blockDAO.block(reason, id);
            connection.commit();
        } catch(SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void unblock(final Long id, final String reason) throws SQLException {
        try {
            CardDAO dao = new CardDAO(connection);
            Optional<CardDetailsDTO> optional = dao.findById(id);
            CardDetailsDTO dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado.".formatted(id))
            );
            if (!dto.blocked()) {
                String message = "O card %s já está bloqueado.".formatted(dto.id());
                throw new CardBlockedException(message);
            }
            BlockDAO blockDAO = new BlockDAO(connection);
            blockDAO.unblock(reason, id);
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }
}
