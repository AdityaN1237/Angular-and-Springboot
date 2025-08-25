// package New_Project.Crud_Operations.modules.auth.security;

// import New_Project.Crud_Operations.modules.auth.repository.BlacklistedAccessTokenRepository;
// import New_Project.Crud_Operations.modules.user.repository.UserRepository;
// import io.jsonwebtoken.Claims;
// import io.jsonwebtoken.Jws;
// import io.jsonwebtoken.JwtException;
// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.security.core.userdetails.UserDetailsService;
// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// import org.springframework.stereotype.Component;
// import org.springframework.web.filter.OncePerRequestFilter;

// import java.io.IOException;

// @Component
// public class JwtAuthFilter extends OncePerRequestFilter {

//     private final JwtUtil jwtUtil;
//     private final UserRepository userRepository;
//     private final BlacklistedAccessTokenRepository blacklistRepo;
//     private final UserDetailsService userDetailsService;

//     public JwtAuthFilter(JwtUtil jwtUtil,
//                          UserRepository userRepository,
//                          BlacklistedAccessTokenRepository blacklistRepo,
//                          UserDetailsService userDetailsService) {
//         this.jwtUtil = jwtUtil;
//         this.userRepository = userRepository;
//         this.blacklistRepo = blacklistRepo;
//         this.userDetailsService = userDetailsService;
//     }

//     @Override
//     protected void doFilterInternal(HttpServletRequest request,
//                                     HttpServletResponse response,
//                                     FilterChain filterChain)
//             throws ServletException, IOException {

//         String path = request.getRequestURI();

//         // Skip JWT validation for /api/auth/**
//         if (path.startsWith("/api/auth/")) {
//             filterChain.doFilter(request, response);
//             return;
//         }

//         String header = request.getHeader("Authorization");
//         System.out.println("Auth Header: " + header); // 🔎 Debug

//         if (header != null && header.startsWith("Bearer ")) {
//             String token = header.substring(7);

//             try {
//                 // Check blacklist
//                 if (blacklistRepo.findByToken(token).isPresent()) {
//                     System.out.println("❌ Token is blacklisted!");
//                     throw new JwtException("Token is blacklisted");
//                 }

//                 // Parse claims
//                 Jws<Claims> claims = jwtUtil.parseClaims(token);
//                 String email = claims.getBody().getSubject();
//                 System.out.println("✅ Extracted email from JWT: " + email);

//                 if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//                     UserDetails userDetails = userDetailsService.loadUserByUsername(email);
//                     System.out.println("✅ Loaded UserDetails: " + userDetails.getUsername());
//                     System.out.println("✅ Authorities: " + userDetails.getAuthorities());

//                     UsernamePasswordAuthenticationToken authToken =
//                             new UsernamePasswordAuthenticationToken(
//                                     userDetails,
//                                     null,
//                                     userDetails.getAuthorities()
//                             );

//                     authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//                     SecurityContextHolder.getContext().setAuthentication(authToken);

//                     System.out.println("🔒 SecurityContext updated with user: " + email);
//                 }

//             } catch (JwtException ex) {
//                 System.out.println("❌ JWT Exception: " + ex.getMessage());
//                 response.setStatus(HttpServletResponse.SC_FORBIDDEN);
//                 return;
//             } catch (Exception e) {
//                 System.out.println("❌ Unexpected error in JwtAuthFilter: " + e.getMessage());
//                 response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
//                 return;
//             }
//         }

//         filterChain.doFilter(request, response);
//     }
// }

package New_Project.Crud_Operations.modules.auth.security;

import New_Project.Crud_Operations.modules.auth.repository.BlacklistedAccessTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final BlacklistedAccessTokenRepository blacklistRepo;
    private final UserDetailsService userDetailsService;

    public JwtAuthFilter(JwtUtil jwtUtil,
                         BlacklistedAccessTokenRepository blacklistRepo,
                         UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.blacklistRepo = blacklistRepo;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Skip JWT validation for /api/auth/**
        if (path.startsWith("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");
        System.out.println("Auth Header: " + header); // 🔎 Debug

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            try {
                // Check blacklist
                if (blacklistRepo.findByToken(token).isPresent()) {
                    System.out.println("❌ Token is blacklisted!");
                    throw new JwtException("Token is blacklisted");
                }

                // Parse claims
                Jws<Claims> claims = jwtUtil.parseClaims(token);
                String email = claims.getBody().getSubject();
                System.out.println("✅ Extracted email from JWT: " + email);

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                    System.out.println("✅ Loaded UserDetails: " + userDetails.getUsername());
                    System.out.println("✅ Authorities: " + userDetails.getAuthorities());

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    System.out.println("🔒 SecurityContext updated with user: " + email);
                }

            } catch (JwtException ex) {
                System.out.println("❌ JWT Exception: " + ex.getMessage());
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return;
            } catch (Exception e) {
                System.out.println("❌ Unexpected error in JwtAuthFilter: " + e.getMessage());
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
