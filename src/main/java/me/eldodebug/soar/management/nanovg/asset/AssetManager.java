package me.eldodebug.soar.management.nanovg.asset;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.util.HashMap;

import org.lwjgl.nanovg.NSVGImage;
import org.lwjgl.nanovg.NanoSVG;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL2;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryUtil;

import me.eldodebug.soar.logger.GlideLogger;
import me.eldodebug.soar.utils.IOUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

public class AssetManager {

	private Minecraft mc = Minecraft.getMinecraft();

	private HashMap<String, NVGAsset> imageCache = new HashMap<String, NVGAsset>();
	private HashMap<Integer, Integer> glTextureCache = new HashMap<Integer, Integer>();
	private HashMap<String, NVGAsset> svgCache = new HashMap<String, NVGAsset>();

	public boolean loadImage(long nvg, int texture, float width, float height) {
		return loadImage(nvg, texture, width, height, 0);
	}

	public boolean loadImage(long nvg, int texture, float width, float height, int flags) {
		if(!glTextureCache.containsKey(texture)) {

			glTextureCache.put(texture, NanoVGGL2.nvglCreateImageFromHandle(nvg, texture, (int) width, - (int) height, flags));

			return true;
		}

		return true;
	}

	public boolean loadImage(long nvg, ResourceLocation location) {
		return loadImage(nvg, location, NanoVG.NVG_IMAGE_REPEATX | NanoVG.NVG_IMAGE_REPEATY | NanoVG.NVG_IMAGE_GENERATE_MIPMAPS);
	}


	public boolean loadImage(long nvg, ResourceLocation location, int flags) {
		if(location == null) {
			return false;
		}

		String key = location.getResourcePath();
		if(!imageCache.containsKey(key)) {

			int[] width = {0};
			int[] height = {0};
			int[] channels = {0};

			ByteBuffer image = IOUtils.resourceToByteBuffer(location);

			if(image == null) {
				return false;
			}

			ByteBuffer buffer = STBImage.stbi_load_from_memory(image, width, height, channels, 4);

			if(buffer == null) {
				return false;
			}

			imageCache.put(location.getResourcePath(), new NVGAsset(NanoVG.nvgCreateImageRGBA(nvg, width[0], height[0], flags, buffer), width[0], height[0]));
			try {
				imageCache.put(key, new NVGAsset(NanoVG.nvgCreateImageRGBA(nvg, width[0], height[0], NanoVG.NVG_IMAGE_REPEATX | NanoVG.NVG_IMAGE_REPEATY | NanoVG.NVG_IMAGE_GENERATE_MIPMAPS, buffer), width[0], height[0]));
			} finally {
				STBImage.stbi_image_free(buffer);
			}

			return true;
		}

		return true;
	}

	public boolean loadImage(long nvg, File file) {
		if(file == null) {
			return false;
		}

		String key = file.getAbsolutePath();
		if(!imageCache.containsKey(key)) {

			int[] width = {0};
			int[] height = {0};
			int[] channels = {0};

			ByteBuffer image = IOUtils.resourceToByteBuffer(file);

			if(image == null) {
				return false;
			}

			ByteBuffer buffer = STBImage.stbi_load_from_memory(image, width, height, channels, 4);

			if(buffer == null) {
				return false;
			}

			try {
				imageCache.put(key, new NVGAsset(NanoVG.nvgCreateImageRGBA(nvg, width[0], height[0], NanoVG.NVG_IMAGE_REPEATX | NanoVG.NVG_IMAGE_REPEATY | NanoVG.NVG_IMAGE_GENERATE_MIPMAPS, buffer), width[0], height[0]));
			} finally {
				STBImage.stbi_image_free(buffer);
			}

			return true;
		}

		return true;
	}

	public boolean loadSvg(long nvg, ResourceLocation location, float width, float height) {
		if(location == null || width <= 0 || height <= 0) {
			return false;
		}

		String name = location.getResourcePath() + "-" + width + "-" + height;

		if(!svgCache.containsKey(name)) {

			NSVGImage svg = null;
			long rasterizer = 0L;
			ByteBuffer image = null;

			try {

				InputStream inputStream = mc.getResourceManager().getResource(location).getInputStream();

				if (inputStream == null) {
					return false;
				}

				StringBuilder resultStringBuilder = new StringBuilder();

				try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
					String line;
					while ((line = br.readLine()) != null) {
						resultStringBuilder.append(line);
					}
				}

				CharSequence s = resultStringBuilder.toString();
				svg = NanoSVG.nsvgParse(s, "px", 96f);

				if (svg == null) {
					return false;
				}

				int w = (int) svg.width();
				int h = (int) svg.height();

				if (w <= 0 || h <= 0) {
					return false;
				}

				float scale = Math.max(width / w, height / h);
				w = (int) (w * scale);
				h = (int) (h * scale);

				if (w <= 0 || h <= 0) {
					return false;
				}

				rasterizer = NanoSVG.nsvgCreateRasterizer();
				if (rasterizer == 0L) {
					return false;
				}

				image = MemoryUtil.memAlloc(w * h * 4);
				NanoSVG.nsvgRasterize(rasterizer, svg, 0, 0, scale, image, w, h, w * 4);

				svgCache.put(name, new NVGAsset(NanoVG.nvgCreateImageRGBA(nvg, w, h, NanoVG.NVG_IMAGE_REPEATX | NanoVG.NVG_IMAGE_REPEATY | NanoVG.NVG_IMAGE_GENERATE_MIPMAPS, image), w, h));

				return true;

			} catch (Exception e) {

				GlideLogger.error("Failed to load svg", e);

				return false;
			} finally {
				if (image != null) {
					MemoryUtil.memFree(image);
				}
				if (rasterizer != 0L) {
					NanoSVG.nsvgDeleteRasterizer(rasterizer);
				}
				if (svg != null) {
					NanoSVG.nsvgDelete(svg);
				}
			}
		}

		return true;
	}

	public int getImage(ResourceLocation location) {
		if(location == null) {
			return -1;
		}
		NVGAsset asset = imageCache.get(location.getResourcePath());
		return asset != null ? asset.getImage() : -1;
	}

	public int getImage(File file) {
		if(file == null) {
			return -1;
		}
		NVGAsset asset = imageCache.get(file.getAbsolutePath());
		return asset != null ? asset.getImage() : -1;
	}

	public int getImage(int texture) {
		Integer image = glTextureCache.get(texture);
		return image != null ? image : -1;
	}

	public void removeImage(long nvg, ResourceLocation location) {
		if(location == null) {
			return;
		}
		NVGAsset asset = imageCache.remove(location.getResourcePath());
		if(asset != null) {
			NanoVG.nvgDeleteImage(nvg, asset.getImage());
		}
	}

	public void removeImage(long nvg, File file) {
		if(file == null) {
			return;
		}
		NVGAsset asset = imageCache.remove(file.getAbsolutePath());
		if(asset != null) {
			NanoVG.nvgDeleteImage(nvg, asset.getImage());
		}
	}

	public int getSvg(ResourceLocation location, float width, float height) {
		if(location == null) {
			return -1;
		}
		String name = location.getResourcePath() + "-" + width + "-" + height;
		NVGAsset asset = svgCache.get(name);
		return asset != null ? asset.getImage() : -1;
	}

	public void removeSvg(long nvg, String path, float width, float height) {
		if(path == null) {
			return;
		}
		String name = path + "-" + width + "-" + height;
		NVGAsset asset = svgCache.remove(name);
		if(asset != null) {
			NanoVG.nvgDeleteImage(nvg, asset.getImage());
		}
	}
}
