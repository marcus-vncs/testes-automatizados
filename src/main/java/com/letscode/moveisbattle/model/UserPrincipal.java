package com.letscode.moveisbattle.model;

import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Adaptador entre AppUser e Spring Security.
 * 
 * Esta classe serve como uma "ponte" entre:
 * - AppUser: nossa entidade de domínio (modelo de negócio)
 * - UserDetails: interface exigida pelo Spring Security
 * 
 * Por que usar um adaptador?
 * - Mantém AppUser limpo e focado nos dados do usuário
 * - Evita misturar lógica de domínio com lógica de segurança
 * - Segue o Princípio da Responsabilidade Única (SRP)
 * 
 * O Spring Security usa esta classe para:
 * - Verificar credenciais no login
 * - Validar permissões e roles
 * - Checar se a conta está ativa, bloqueada, etc.
 */
@AllArgsConstructor  // Lombok cria um construtor com todos os parâmetros
public class UserPrincipal implements UserDetails {

    // Referência ao usuário real do nosso domínio
    private final AppUser appUser;

    /**
     * Retorna as permissões do usuário (roles).
     * 
     * No nosso caso, cada usuário tem apenas um papel: USER ou ADMIN
     * 
     * @return lista com a role do usuário
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(appUser.getAppUserRole().name());
        return Collections.singletonList(authority);
    }

    /**
     * Retorna a senha criptografada do usuário.
     * 
     * Usada pelo Spring Security para comparar no login.
     * 
     * @return senha criptografada (BCrypt)
     */
    @Override
    public String getPassword() {
        return appUser.getPassword();
    }

    /**
     * Retorna o nome de usuário para login.
     * 
     * No nosso sistema, usamos o EMAIL como username.
     * 
     * @return email do usuário
     */
    @Override
    public String getUsername() {
        return appUser.getEmail();
    }

    /**
     * Verifica se a conta não expirou.
     * 
     * No nosso sistema, contas nunca expiram, então sempre retorna true.
     * 
     * @return sempre true
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Verifica se a conta não está bloqueada.
     * 
     * @return true se a conta não está bloqueada, false se está
     */
    @Override
    public boolean isAccountNonLocked() {
        return !appUser.getLocked();
    }

    /**
     * Verifica se as credenciais (senha) não expiraram.
     * 
     * No nosso sistema, senhas nunca expiram, então sempre retorna true.
     * 
     * @return sempre true
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Verifica se a conta está ativada.
     * 
     * Usuário só pode logar se confirmou o email (enabled = true).
     * 
     * @return true se a conta foi confirmada, false se ainda não
     */
    @Override
    public boolean isEnabled() {
        return appUser.getEnabled();
    }

    /**
     * Retorna o objeto AppUser original.
     * 
     * Útil para acessar dados adicionais do usuário além dos
     * fornecidos pela interface UserDetails.
     * 
     * @return objeto AppUser completo
     */
    public AppUser getAppUser() {
        return appUser;
    }
}

