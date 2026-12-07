package com.umesh.eventbooking.users.filter;

import com.umesh.eventbooking.users.entity.UserPrinciple;
import com.umesh.eventbooking.users.service.CustomUserDetailsService;
import com.umesh.eventbooking.users.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService){
        this.jwtService=jwtService;
        this.userDetailsService=userDetailsService;
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
      String authorizationHeader=request.getHeader("Authorization");
      if(authorizationHeader==null || !authorizationHeader.startsWith(" Bearer")){
          filterChain.doFilter(request,response);
          return;
      }
      String token=authorizationHeader.substring(7);
      try{
          Long userId=jwtService.extractUserId(token);
          if(SecurityContextHolder.getContext().getAuthentication()==null){
              UserPrinciple userPrinciple= (UserPrinciple) userDetailsService.loadUserByUsername(userId);
              if(jwtService.isTokenValid(token,userPrinciple.getUser().getUserId())&& userPrinciple.isEnabled()){
                  UsernamePasswordAuthenticationToken authentication=new UsernamePasswordAuthenticationToken(userPrinciple
                          ,null,
                          userPrinciple.getAuthorities());
                 authentication.setDetails(
                         new WebAuthenticationDetailsSource().buildDetails(request)
                 );
                 SecurityContextHolder.getContext().setAuthentication(authentication);
              }

          }


      }catch (JwtException | IllegalArgumentException ex){

      }
      filterChain.doFilter(request,response);
    }
}
