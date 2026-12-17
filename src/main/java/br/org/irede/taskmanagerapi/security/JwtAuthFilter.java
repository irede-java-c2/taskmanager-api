package br.org.irede.taskmanagerapi.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;
    private final UsuarioDetailsService usuarioDetailsService;
    
    public JwtAuthFilter(JwtService jwtService, 
            UsuarioDetailsService usuarioDetailsService){
        this.jwtService = jwtService;
        this.usuarioDetailsService = usuarioDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
        HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // recupero o campo Authorization
        String header = request.getHeader("Authorization");
        //verifico se esta vazio ou o conteudo é diferente do esperado
        if(header == null || !header.startsWith("Bearer ")){
            //deixo seguir a requisicao
            filterChain.doFilter(request, response);
            return;
        }
        
        //o campo Authorization possui conteudo esperado
        // quem é o usuario
        try{
            // pegando somente o token, sem o bearer
            String token = header.substring(7);
            //verifico se é valido e pego o username == email
            String email = jwtService.validarEObterEmail(token);
            //carrego o contexto do usuario
            UserDetails usuario = usuarioDetailsService.loadUserByUsername(email);
            //avisando para o spring que o usuario esta autenticado
            UsernamePasswordAuthenticationToken autenticacao =
                new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(autenticacao);
        }catch(JWTVerificationException | UsernameNotFoundException e){
            // TODO detalhar o erro
        }
        
        filterChain.doFilter(request, response);
        
    }
    
}
