package me.eldodebug.soar.management.remote.update;

import java.net.URI;

import com.google.gson.JsonObject;
import me.eldodebug.soar.Glide;
import me.eldodebug.soar.GlideMeta;
import me.eldodebug.soar.utils.JsonUtils;
import me.eldodebug.soar.utils.Multithreading;
import me.eldodebug.soar.utils.network.HttpUtils;

public class Update {

    String updateLink = GlideMeta.API;
    String updateVersionString = "something is broken lmao";
    int updateBuildID = 0;
    boolean discontinued = false;

    public UpdateChangelog updateChangelog;

    public static URI parseSafeHttpsUri(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            URI uri = new URI(trimmed);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                return null;
            }
            String host = uri.getHost();
            if (host == null || host.isEmpty() || uri.getRawUserInfo() != null) {
                return null;
            }
            return uri;
        } catch (Exception e) {
            return null;
        }
    }

    public void setUpdateLink(String in){
        URI safe = parseSafeHttpsUri(in);
        this.updateLink = safe != null ? safe.toString() : GlideMeta.API;
    }
    public String getUpdateLink(){
        return updateLink;
    }
    public URI getSafeUpdateUri() {
        return parseSafeHttpsUri(this.updateLink);
    }

    public void setVersionString(String in){
        this.updateVersionString = in;
    }
    public String getVersionString(){
        return updateVersionString;
    }

    public void setBuildID(int in){this.updateBuildID = in;}
    public int getBuildID(){
        return updateBuildID;
    }

    public void setDiscontinued(boolean in){
        this.discontinued = in;
    }
    public boolean getDiscontinued(){
        return discontinued;
    }


    public void check(){
        try{
            Multithreading.runAsync(this::checkUpdates);
        } catch (Exception ignored){}
    }

    public void checkForUpdates(){
        Glide g = Glide.getInstance();
        if (GlideMeta.VERSION_IDENTIFIER < this.updateBuildID){
            g.setUpdateNeeded(true);
            updateChangelog = new UpdateChangelog(g);
        }
    }

    private void checkUpdates() {
        JsonObject jsonObject = HttpUtils.readJson(GlideMeta.API + "/data/meta/client.json", null);
        if (jsonObject != null) {
            setUpdateLink(JsonUtils.getStringProperty(jsonObject, "updatelink", GlideMeta.API));
            setVersionString(JsonUtils.getStringProperty(jsonObject, "latestversionstring", "something is broken lmao"));
            setBuildID(JsonUtils.getIntProperty(jsonObject, "latestversion", 0));
            setDiscontinued(JsonUtils.getBooleanProperty(jsonObject, "discontinued", false));
            checkForUpdates();
        }
    }

}
