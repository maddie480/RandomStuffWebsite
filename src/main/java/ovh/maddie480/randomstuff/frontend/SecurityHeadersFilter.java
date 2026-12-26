package ovh.maddie480.randomstuff.frontend;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;

/**
 * A filter adding a Content-Security-Policy header on all non-static files.
 */
public class SecurityHeadersFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        String csp = "default-src 'self'; " + // only allow stuff from the site by default
                "style-src 'self' 'unsafe-inline'; " + // necessary to hide stuff dynamically and such
                "object-src 'none'; "; // this is mega deprecated

        if (req.getRequestURI().equals("/gamebanana/arbitrary-mod-app-settings")) {
            // allow iframes from GameBanana
            csp += "frame-ancestors https://gamebanana.com; ";
        } else {
            // don't allow iframes at all
            csp += "frame-ancestors 'none'; ";
        }

        // allow data URLs for images by default (for some Bootstrap elements) and other stuff as necessary
        if (req.getRequestURI().equals("/celeste/mod-browser")) {
            csp += "img-src 'self' data: https://*.0x0a.de https://files.catbox.moe https://github.com " +
                    "https://raw.githubusercontent.com https://em-content.zobj.net https://cdn.discordapp.com " +
                    "https://everestapi.github.io https://images.gamebanana.com https://files.gamebanana.com " +
                    "https://i.kym-cdn.com https://bunshine.neocities.org https://i.ibb.co https://puu.sh " +
                    "https://i.imgur.com https://www.gstatic.com https://i.pinimg.com; ";
        } else if ("/celeste/olympus-news".equals(req.getRequestURI())) {
            csp += "img-src 'self' data: https://everestapi.github.io; ";
        } else if ("/lnj-emotes".equals(req.getRequestURI())) {
            csp += "img-src 'self' data: https://cdn.discordapp.com; ";
        } else {
            csp += "img-src 'self' data:; ";
        }

        if ("/static/get-mod-dl-links-with-gbapi.html".equals(req.getRequestURI())) {
            // allow calling the GameBanana API
            csp += "connect-src 'self' https://gamebanana.com; ";
        }
        res.setHeader("Content-Security-Policy", csp);

        if (Arrays.asList("/celeste/update-checker-status", "/fonts/Renogare.otf").contains(req.getRequestURI())) {
            // allow those to be accessed from GameBanana.
            res.setHeader("Access-Control-Allow-Origin", "https://gamebanana.com");
        }
        if ("/fonts/VT323-Regular.ttf".equals(req.getRequestURI())) {
            res.setHeader("Access-Control-Allow-Origin", "http://live-chat.maddie480.ovh:11587");
        }

        chain.doFilter(req, res);

        if (Arrays.asList("text/yaml", "application/json").contains(res.getHeader("Content-Type"))) {
            // allow most JSON and YAML APIs to be called from anywhere.
            res.setHeader("Access-Control-Allow-Origin", "*");
            res.setHeader("Access-Control-Expose-Headers", "X-Total-Count");
        }
    }
}
