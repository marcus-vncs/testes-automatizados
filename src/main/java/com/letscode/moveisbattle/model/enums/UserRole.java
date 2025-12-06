package com.letscode.moveisbattle.model.enums;

/**
 * Enum que define os papéis/perfis de usuário na aplicação.
 * 
 * Perfis disponíveis:
 * - USER: Usuário comum, pode jogar e ver o ranking
 * - ADMIN: Administrador, tem permissões extras (se implementado)
 * 
 * Este enum é usado pelo Spring Security para controlar acessos.
 */
public enum UserRole {
    /** Usuário comum */
    USER,
    
    /** Administrador do sistema */
    ADMIN
}
