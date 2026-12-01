package com.exemplo.irrigacao_backend.config;

import com.exemplo.irrigacao_backend.service.AuthService;
import com.exemplo.irrigacao_backend.repository.DispositivoIoTRepository;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.*;
import java.util.Map;
@Configuration
public class ApiAccessConfig implements WebMvcConfigurer {
 private final AuthService auth;private final DispositivoIoTRepository dispositivos;
 public ApiAccessConfig(AuthService a,DispositivoIoTRepository d){auth=a;dispositivos=d;}
 @Override public void addInterceptors(InterceptorRegistry r){r.addInterceptor(new HandlerInterceptor(){
  @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler)throws Exception{
   String path=req.getRequestURI().substring(req.getContextPath().length());String method=req.getMethod();
   if(method.equals("POST")&&(path.equals("/api/usuarios")||path.equals("/api/auth/login")))return true;
   Long uid=auth.autenticar(req.getHeader("Authorization"));if(uid==null)return negar(res,401,"Token ausente ou invalido");
   Object raw=req.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
   Map<?,?> vars=raw instanceof Map<?,?> m?m:Map.of();
   if(vars.containsKey("uid")&&!uid.toString().equals(String.valueOf(vars.get("uid"))))return negar(res,403,"Acesso negado");
   String pattern=String.valueOf(req.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
   if(pattern.startsWith("/api/umidade/")||pattern.startsWith("/api/dispositivos/")||pattern.startsWith("/api/irrigacao/")){
    Object id=vars.get("id");if(id==null)id=vars.get("dispositivoId");
    if(id==null||!dispositivos.existsByIdentificadorAndUsuario_Id(id.toString(),uid))return negar(res,403,"Dispositivo nao pertence ao usuario");
   }
   return true;
  }
 }).addPathPatterns("/api/**");}
 private static boolean negar(HttpServletResponse r,int status,String msg)throws java.io.IOException{r.setStatus(status);r.setContentType("application/json;charset=UTF-8");r.getWriter().write("{\"status\":"+status+",\"message\":\""+msg+"\"}");return false;}
}
