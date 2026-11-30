package me.eldodebug.soar.utils.network;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import me.eldodebug.soar.logger.GlideLogger;

public class HttpUtils {

    private static final int PUNYCODE_TMIN = 1;
    private static final int PUNYCODE_TMAX = 26;
    private static final int PUNYCODE_SKEW = 38;
    private static final int PUNYCODE_DAMP = 700;
    private static final int PUNYCODE_INITIAL_BIAS = 72;
    private static final int PUNYCODE_INITIAL_N = 128;
    
    private static final int MAX_REDIRECTS = 3;
    private static final int MAX_TEXT_RESPONSE_CHARS = 1024 * 1024; // 1 MB
    private static final long MAX_DOWNLOAD_BYTES = 64L * 1024L * 1024L; // 64 MB

    private static String ACCEPTED_RESPONSE = "application/json";
    private static Gson gson = new Gson();
    
    public static JsonObject readJson(HttpURLConnection connection) {
        if (connection == null) {
            return null;
        }
        String response = readResponse(connection);
        return response != null && !response.isEmpty() ? gson.fromJson(response, JsonObject.class) : null;
    }
	
    public static JsonObject postJson(String url, Object request) {
    	
        HttpURLConnection connection = setupConnection(url, UserAgents.MOZILLA, 5000, false);
        if (connection == null) {
            return null;
        }
        connection.setDoOutput(true);
        connection.addRequestProperty("Content-Type", ACCEPTED_RESPONSE);
        connection.addRequestProperty("Accept", ACCEPTED_RESPONSE);

        try {
            connection.setRequestMethod("POST");
            try (java.io.OutputStream os = connection.getOutputStream()) {
                os.write(gson.toJson(request).getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
        	GlideLogger.error("Failed to post json", e);
        	connection.disconnect();
        	return null;
        }
        
        return readJson(connection);
    }

    private static boolean isRedirectStatus(int status) {
        return status == HttpURLConnection.HTTP_MOVED_PERM
                || status == HttpURLConnection.HTTP_MOVED_TEMP
                || status == HttpURLConnection.HTTP_SEE_OTHER
                || status == 307
                || status == 308;
    }

    private static boolean isAllowedRedirect(URL from, URL to, boolean allowCrossHostHttps) {
        if (from == null || to == null) {
            return false;
        }
        String fromProto = from.getProtocol();
        String toProto = to.getProtocol();
        if (!"http".equalsIgnoreCase(toProto) && !"https".equalsIgnoreCase(toProto)) {
            return false;
        }
        // Never allow HTTPS to HTTP downgrade
        if ("https".equalsIgnoreCase(fromProto) && !"https".equalsIgnoreCase(toProto)) {
            return false;
        }
        String fromHost = from.getHost() != null ? from.getHost().toLowerCase() : "";
        String toHost = to.getHost() != null ? to.getHost().toLowerCase() : "";
        if (toHost.isEmpty()) {
            return false;
        }
        if (fromHost.equals(toHost)) {
            return true;
        }
        boolean fromGlidePages = fromHost.equals("glideclient.github.io");
        boolean toGlideDomain = toHost.equals("glideclient.com") || toHost.endsWith(".glideclient.com");
        boolean fromGlideDomain = fromHost.equals("glideclient.com") || fromHost.endsWith(".glideclient.com");
        boolean toGlidePages = toHost.equals("glideclient.github.io");
        if ((fromGlidePages && toGlideDomain) || (fromGlideDomain && toGlidePages)) {
            return true;
        }
        return allowCrossHostHttps && "https".equalsIgnoreCase(toProto);
    }

    private static HttpURLConnection openWithSafeRedirects(String url, Map<String, String> headers, String userAgent, int timeout, boolean useCaches, boolean allowCrossHostHttps) {
        String currentUrl = url;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            HttpURLConnection connection = setupConnection(currentUrl, userAgent, timeout, useCaches);
            if (connection == null) {
                return null;
            }
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    connection.addRequestProperty(entry.getKey(), entry.getValue());
                }
            }
            try {
                int status = connection.getResponseCode();
                if (isRedirectStatus(status)) {
                    String location = connection.getHeaderField("Location");
                    URL base = connection.getURL();
                    connection.disconnect();
                    if (location == null || location.trim().isEmpty() || hop == MAX_REDIRECTS) {
                        GlideLogger.error("Blocked or exceeded HTTP redirect limit for: " + currentUrl);
                        return null;
                    }
                    URL nextUrl = new URL(base, location.trim());
                    if (!isAllowedRedirect(base, nextUrl, allowCrossHostHttps)) {
                        GlideLogger.error("Blocked unsafe redirect from " + base + " to " + nextUrl);
                        return null;
                    }
                    currentUrl = nextUrl.toString();
                    continue;
                }
                return connection;
            } catch (IOException e) {
                connection.disconnect();
                GlideLogger.error("Failed to open HTTP connection", e);
                return null;
            }
        }
        return null;
    }

    public static String readResponse(HttpURLConnection connection) {
        return readResponse(connection, 0);
    }

    private static String readResponse(HttpURLConnection connection, int hop) {
        if (connection == null) {
            return "";
        }

        try {
            int status = connection.getResponseCode();
            if (isRedirectStatus(status)) {
                String redirection = connection.getHeaderField("Location");
                URL base = connection.getURL();
                connection.disconnect();
                if (redirection == null || redirection.trim().isEmpty() || hop >= MAX_REDIRECTS) {
                    GlideLogger.error("Blocked or exceeded HTTP redirect limit");
                    return "";
                }
                URL nextUrl = new URL(base, redirection.trim());
                if (!isAllowedRedirect(base, nextUrl, false)) {
                    GlideLogger.error("Blocked unsafe redirect from " + base + " to " + nextUrl);
                    return "";
                }
                HttpURLConnection redirected = setupConnection(nextUrl.toString(), UserAgents.MOZILLA, 5000, false);
                return redirected != null ? readResponse(redirected, hop + 1) : "";
            }

            InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            if (stream == null) {
                return "";
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                return readBoundedText(br, true);
            }
        } catch (IOException e) {
        	GlideLogger.error("Failed to read response", e);
        } finally {
            connection.disconnect();
        }

        return "";
    }
    
	public static JsonObject readJson(String url, Map<String, String> headers, String userAgents) {
		
        HttpURLConnection connection = openWithSafeRedirects(url, headers, userAgents, 5000, false, false);
        if (connection == null) {
            return null;
        }
        try {
            InputStream is = connection.getResponseCode() != 200 ? connection.getErrorStream() : connection.getInputStream();
            if (is == null) {
                return null;
            }
            try (BufferedReader rd = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String body = readBoundedText(rd, false);
                return body != null ? gson.fromJson(body, JsonObject.class) : null;
            }
        } catch (Exception e) {
        	GlideLogger.error("Failed to read json", e);
        } finally {
            connection.disconnect();
        }
        
        return null;
	}
	
	public static JsonObject readJson(String url, Map<String, String> headers) {
		return readJson(url, headers, UserAgents.MOZILLA);
	}
	
    private static String readBoundedText(BufferedReader br, boolean preserveNewlines) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            if (sb.length() + line.length() + 1 > MAX_TEXT_RESPONSE_CHARS) {
                GlideLogger.error("HTTP response exceeded size limit (" + MAX_TEXT_RESPONSE_CHARS + " chars)");
                return null;
            }
            sb.append(line);
            if (preserveNewlines) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }
	
	public static boolean downloadFile(String url, File outputFile, String userAgent, int timeout, boolean useCaches) {
		if (url == null || outputFile == null) {
			return false;
		}
        url = url.replace(" ", "%20");
        HttpURLConnection connection = openWithSafeRedirects(url, null, userAgent, timeout, useCaches, true);
        if (connection == null) {
            return false;
        }
        
        boolean success = false;
        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                GlideLogger.error("Download failed with HTTP status " + status + " for: " + url);
                return false;
            }
            long contentLength = connection.getContentLengthLong();
            if (contentLength > MAX_DOWNLOAD_BYTES) {
                GlideLogger.error("Download exceeds max allowed size (" + MAX_DOWNLOAD_BYTES + " bytes): " + url);
                return false;
            }
            try (BufferedInputStream in = new BufferedInputStream(connection.getInputStream());
                 FileOutputStream fileOut = new FileOutputStream(outputFile)) {
                byte[] buffer = new byte[8192];
                long total = 0;
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    total += bytesRead;
                    if (total > MAX_DOWNLOAD_BYTES) {
                        GlideLogger.error("Download aborted: exceeded max size (" + MAX_DOWNLOAD_BYTES + " bytes): " + url);
                        return false;
                    }
                    fileOut.write(buffer, 0, bytesRead);
                }
            }
            success = true;
            return true;
        } catch (Exception e) {
            GlideLogger.error("Failed to download file: " + url, e);
            return false;
        } finally {
            connection.disconnect();
            if (!success && outputFile.exists()) {
                outputFile.delete();
            }
        }
	}
	
	public static boolean downloadFile(String url, File outputFile, String userAgents) {
		return downloadFile(url, outputFile, userAgents, 5000, false);
	}
	
	public static boolean downloadFile(String url, File outputFile) {
		return downloadFile(url, outputFile, UserAgents.MOZILLA, 5000, false);
	}
	
	public static HttpURLConnection setupConnection(String url, String userAgent, int timeout, boolean useCaches) {
		
		try {
			URL parsed = new URL(url);
			String proto = parsed.getProtocol();
			if (!"http".equalsIgnoreCase(proto) && !"https".equalsIgnoreCase(proto)) {
				GlideLogger.error("Blocked non-HTTP(S) URL: " + url);
				return null;
			}
			HttpURLConnection connection = ((HttpURLConnection) parsed.openConnection());
			
	        connection.setRequestMethod("GET");
	        connection.setInstanceFollowRedirects(false);
	        connection.setUseCaches(useCaches);
	        connection.addRequestProperty("User-Agent", userAgent);
	        connection.setRequestProperty("Accept-Language", "en-US");
	        connection.setRequestProperty("Accept-Charset","UTF-8");
	        connection.setReadTimeout(timeout);
	        connection.setConnectTimeout(timeout);
	        
	        return connection;
		} catch (Exception e) {
			GlideLogger.error("Failed to setup connection");
		}
        
		return null;
	}
	
	public static String encode(String url) {
		try {
			return URLEncoder.encode(url, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			return "";
		}
	}
	
	public static String decode(String url) {
		try {
			return URLDecoder.decode(url, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			return "";
		}
	}
	
    public static String punycode(String url) {
    	
        int protoEnd = url.indexOf("://");

        if(protoEnd < 0) {
            protoEnd = 0;
        } else {
            protoEnd += 3;
        }

        int hostEnd = url.indexOf('/', protoEnd);
        
        if(hostEnd < 0) {
            hostEnd = url.length();
        }

        String hostname = url.substring(protoEnd, hostEnd);
        boolean doTransform = false;

        for(int i = 0; i < hostname.length(); i++) {
            if(hostname.charAt(i) >= 128) {
                doTransform = true;
                break;
            }
        }

        if(!doTransform) {
            return url;
        }

        String[] parts = hostname.split("\\.");
        StringBuilder sb = new StringBuilder();
        boolean first = true;

        sb.append(url, 0, protoEnd);

        for(String p: parts) {
        	
            doTransform = false;

            for(int i = 0; i < p.length(); i++) {
                if(p.charAt(i) >= 128) {
                    doTransform = true;
                    break;
                }
            }

            if(first)
                first = false;
            else
                sb.append('.');

            if(doTransform)
                sb.append(punycodeEncodeString(p.codePoints().toArray()));
            else
                sb.append(p);
        }

        sb.append(url, hostEnd, url.length());
        return sb.toString();
    }

    private static int punycodeBiasAdapt(int delta, int numPoints, boolean firstTime) {
    	
        if(firstTime) {
            delta /= PUNYCODE_DAMP;
        } else {
            delta /= 2;
        }

        int k = 0;
        
        delta = delta + delta / numPoints;

        while(delta > ((36 - PUNYCODE_TMIN) * PUNYCODE_TMAX) / 2) {
            delta /= 36 - PUNYCODE_TMIN;
            k += 36;
        }

        return k + ((36 - PUNYCODE_TMIN + 1) * delta) / (delta + PUNYCODE_SKEW);
    }

    private static void punycodeEncodeNumber(StringBuilder dst, int q, int bias) {
    	
        boolean keepGoing = true;

        for(int k = 36; keepGoing; k += 36) {
        	
            int t = k - bias;
            
            if(t < PUNYCODE_TMIN) {
                t = PUNYCODE_TMIN;
            } else if(t > PUNYCODE_TMAX) {
                t = PUNYCODE_TMAX;
            }

            int digit;
            
            if(q < t) {
                digit = q;
                keepGoing = false;
            } else {
                digit = t + (q - t) % (36 - t);
                q = (q - t) / (36 - t);
            }

            if(digit < 26) {
                dst.append((char) ('a' + digit));
            } else {
                dst.append((char) ('0' + digit - 26));
            }
        }
    }

    private static String punycodeEncodeString(int[] input) {
    	
        StringBuilder output = new StringBuilder();

        for(int i = 0; i < input.length; i++) {
            if(input[i] < 128) {
                output.append((char) input[i]);
            }
        }

        int n = PUNYCODE_INITIAL_N;
        int delta = 0;
        int bias = PUNYCODE_INITIAL_BIAS;
        int h = output.length();
        int b = h;

        if(b > 0)
            output.append('-');

        while(h < input.length) {
        	
            int m = Integer.MAX_VALUE;
            
            for(int i = 0; i < input.length; i++) {
                if(input[i] >= n && input[i] < m)
                    m = input[i];
            }

            delta = delta + (m - n) * (h + 1);
            n = m;

            for(int i = 0; i < input.length; i++) {
            	
                int c = input[i];

                if(c < n)
                    delta++;

                if(c == n) {
                    punycodeEncodeNumber(output, delta, bias);
                    bias = punycodeBiasAdapt(delta, h + 1, h == b);
                    delta = 0;
                    h++;
                }
            }

            delta++;
            n++;
        }

        return "xn--" + output.toString();
    }
}
