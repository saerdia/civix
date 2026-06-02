/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.infrastructure.repository;

import civix.core.model.entities.Token;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author A1047782
 */
public interface TokenRepository extends JpaRepository<Token, Integer> {

   
    Optional<Token> findByTokenHashAndTypeAndTargetType(byte[] tokenHash, String type, String targetType);

    
    Optional<Token> findByTokenHash(byte[] tokenHash);

    @Modifying
    @Transactional
    @Query("UPDATE Token t SET t.revokedAt = now() WHERE t.type = :type AND t.targetType = :targetType AND t.targetId = :targetId")
    void revokeTokens(@Param("type") String type, @Param("targetType") String targetType, @Param("targetId") int targetId);

//    @Modifying
//    @Transactional
//    @Query("UPDATE Token t SET t.revokedAt = now(), t.usedAt = now() WHERE t.id = :id")
//    void useAndRevoke(@Param("id") Integer id);

//    @Query("SELECT t FROM Token t WHERE t.type = :type AND t.targetType = :targetType AND t.targetId = :targetId AND t.revokedAt IS NOT NULL")
//    Optional<Token> findValidToken(String type, String targetType, int targetId);
    
}
