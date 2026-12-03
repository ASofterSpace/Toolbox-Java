/**
 * Unlicensed code created by A Softer Space, 2024
 * www.asofterspace.com/licenses/unlicense.txt
 */
package com.asofterspace.toolbox.images;

import com.asofterspace.toolbox.utils.StrUtils;

import java.awt.Canvas;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.ArrayList;
import java.util.List;


/**
 * A single text layer in a multi-layered image
 *
 * @author Moya, 2024
 */
public class ImageLayerBasedOnText extends ImageLayer  {

	private String text;

	private String fontName;

	private Integer fontSize;

	private ColorRGBA textColor;

	private Integer outlineSize;

	private ColorRGBA outlineColor;

	private Integer savedDrawOffsetY = null;
	private Integer savedLineHeight = null;
	private List<String> savedTextInNewLines = null;

	private boolean parseNewLines = true;


	public ImageLayerBasedOnText(int offsetX, int offsetY, String text, String fontName, Integer fontSize,
		ColorRGBA textColor, Integer outlineSize, ColorRGBA outlineColor) {

		super(offsetX, offsetY);
		this.text = text;
		this.fontName = fontName;
		this.fontSize = fontSize;
		this.textColor = textColor;
		this.outlineSize = outlineSize;
		this.outlineColor = outlineColor;
	}

	public void drawOnto(Image ontoImage) {

		if ((text != null) && (!"".equals(text))) {

			Integer s = outlineSize;
			if ((s != null) && (outlineColor != null)) {
				if (s > 0) {
					drawOutline(ontoImage, -s, 0);
					drawOutline(ontoImage, 0, s);
					drawOutline(ontoImage, s, 0);
					drawOutline(ontoImage, 0, -s);
					if (s > 1) {
						int sH = (s+1)/2;
						drawOutline(ontoImage, -sH, -sH);
						drawOutline(ontoImage, -sH, sH);
						drawOutline(ontoImage, sH, -sH);
						drawOutline(ontoImage, sH, sH);
						if (s > 2) {
							drawOutline(ontoImage, -sH, 0);
							drawOutline(ontoImage, 0, sH);
							drawOutline(ontoImage, sH, 0);
							drawOutline(ontoImage, 0, -sH);
							if (s > 3) {
								int sT = (s+1)/3;
								int s2 = ((3*s)+1)/4;
								drawOutline(ontoImage, -sT, -s2);
								drawOutline(ontoImage, -sT, s2);
								drawOutline(ontoImage, sT, -s2);
								drawOutline(ontoImage, sT, s2);
								drawOutline(ontoImage, -s2, -sT);
								drawOutline(ontoImage, -s2, sT);
								drawOutline(ontoImage, s2, -sT);
								drawOutline(ontoImage, s2, sT);
								if (s > 4) {
									int s5 = (s+1)/5;
									int s8 = ((8*s)+1)/9;
									drawOutline(ontoImage, -s5, -s8);
									drawOutline(ontoImage, -s5, s8);
									drawOutline(ontoImage, s5, -s8);
									drawOutline(ontoImage, s5, s8);
									drawOutline(ontoImage, -s8, -s5);
									drawOutline(ontoImage, -s8, s5);
									drawOutline(ontoImage, s8, -s5);
									drawOutline(ontoImage, s8, s5);
									if (s > 5) {
										drawOutline(ontoImage, -s2, 0);
										drawOutline(ontoImage, 0, s2);
										drawOutline(ontoImage, s2, 0);
										drawOutline(ontoImage, 0, -s2);
										if (s > 6) {
											drawOutline(ontoImage, -sT, -sT);
											drawOutline(ontoImage, -sT, sT);
											drawOutline(ontoImage, sT, -sT);
											drawOutline(ontoImage, sT, sT);
										}
									}
								}
							}
						}
					}
				}
			}

			// not currently supported with transparent drawing!
			Boolean useAntiAliasing = false;

			if (parseNewLines) {
				List<String> curTextInNewLines = getTextInNewLines();
				int i = 0;
				// the height of each line, plus the height of the space in between
				// should be aligned with MAGIC CALCULATION 1 below
				int lineAndSpaceHeight = getLineHeight() + (getLineHeight() / 10);
				for (String line : curTextInNewLines) {
					ontoImage.drawTextTransparently(line, (i*lineAndSpaceHeight) + offsetY - getDrawOffsetY(),
						null, null, offsetX,
						fontName, fontSize, useAntiAliasing, textColor);
					i++;
				}
			} else {
				ontoImage.drawTextTransparently(text, offsetY - getDrawOffsetY(),
					null, null, offsetX,
					fontName, fontSize, useAntiAliasing, textColor);
			}
		}
	}

	private void drawOutline(Image ontoImage, int atX, int atY) {

		Boolean useAntiAliasing = false;

		if (parseNewLines) {
			List<String> curTextInNewLines = getTextInNewLines();
			int i = 0;
			// the height of each line, plus the height of the space in between
			// should be aligned with MAGIC CALCULATION 1 below
			int lineAndSpaceHeight = getLineHeight() + (getLineHeight() / 10);
			for (String line : curTextInNewLines) {
				ontoImage.drawTextTransparently(line, (i*lineAndSpaceHeight) + offsetY + atY - getDrawOffsetY(),
				null, null, offsetX+atX,
					fontName, fontSize, useAntiAliasing, outlineColor);
				i++;
			}
		} else {
			ontoImage.drawTextTransparently(text, offsetY + atY - getDrawOffsetY(),
				null, null, offsetX+atX,
				fontName, fontSize, useAntiAliasing, outlineColor);
		}
	}

	private int getDrawOffsetY() {
		if (savedDrawOffsetY != null) {
			return savedDrawOffsetY;
		}

		Font font = new Font(fontName, Font.PLAIN, fontSize);
		Canvas c = new Canvas();
		FontMetrics metrics = c.getFontMetrics(font);

		savedDrawOffsetY = metrics.getMaxDescent();

		return savedDrawOffsetY;
	}

	private int getLineHeight() {
		if (savedLineHeight == null) {
			// we use up- and low chars, but also the text itself, as it might contain
			// some even higher / lower characters
			String stringContainingUpAndLowChars = "ABCgqp" + text;
			savedLineHeight = Image.getTextDimensionsHeight(
				stringContainingUpAndLowChars, fontName, fontSize);
		}

		return savedLineHeight;
	}

	private List<String> getTextInNewLines() {
		if (savedTextInNewLines == null) {
			if (parseNewLines) {
				savedTextInNewLines = StrUtils.split(text, "\\n");
			} else {
				savedTextInNewLines = new ArrayList<>();
				savedTextInNewLines.add(text);
			}
		}
		return savedTextInNewLines;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
		this.savedDrawOffsetY = null;
		this.savedLineHeight = null;
		this.savedTextInNewLines = null;
	}

	public String getFontName() {
		return fontName;
	}

	public void setFontName(String fontName) {
		this.fontName = fontName;
		this.savedDrawOffsetY = null;
		this.savedLineHeight = null;
	}

	public Integer getFontSize() {
		return fontSize;
	}

	public void setFontSize(Integer fontSize) {
		this.fontSize = fontSize;
		this.savedDrawOffsetY = null;
		this.savedLineHeight = null;
	}

	public ColorRGBA getTextColor() {
		return textColor;
	}

	public void setTextColor(ColorRGBA textColor) {
		this.textColor = textColor;
	}

	public Integer getOutlineSize() {
		return outlineSize;
	}

	public void setOutlineSize(Integer outlineSize) {
		this.outlineSize = outlineSize;
	}

	public ColorRGBA getOutlineColor() {
		return outlineColor;
	}

	public void setOutlineColor(ColorRGBA outlineColor) {
		this.outlineColor = outlineColor;
	}

	public int getWidth() {
		if (parseNewLines) {
			int maxWidth = 0;
			List<String> curTextInNewLines = getTextInNewLines();
			for (String line : curTextInNewLines) {
				maxWidth = Math.max(maxWidth, Image.getTextDimensionsWidth(line, fontName, fontSize));
			}
			return maxWidth;
		}
		return Image.getTextDimensionsWidth(text, fontName, fontSize);
	}

	public int getHeight() {
		if (parseNewLines) {
			List<String> curTextInNewLines = getTextInNewLines();
			// the height of each line, plus the height of the spaces in between
			// should be aligned with MAGIC CALCULATION 1 above
			return (curTextInNewLines.size() * getLineHeight()) +
				((curTextInNewLines.size() - 1) * (getLineHeight() / 10));
		}
		return getLineHeight();
	}

	public ImageLayerBasedOnText copy() {
		ImageLayerBasedOnText result = new ImageLayerBasedOnText(
			offsetX, offsetY, text, fontName, fontSize, textColor, outlineSize, outlineColor
		);
		result.setParseNewLines(parseNewLines);
		return result;
	}

	public ImageLayerBasedOnImage convertToImageLayerBasedOnImage() {
		Image baseImg = new Image(getWidth(), getHeight(), new ColorRGBA(0, 0, 0, 0));
		int prevX = offsetX;
		int prevY = offsetY;
		offsetX = 0;
		offsetY = 0;
		drawOnto(baseImg);
		offsetX = prevX;
		offsetY = prevY;
		return new ImageLayerBasedOnImage(offsetX, offsetY, baseImg, text);
	}

	public boolean getParseNewLines() {
		return parseNewLines;
	}

	public void setParseNewLines(boolean parseNewLines) {
		this.parseNewLines = parseNewLines;
		this.savedTextInNewLines = null;
		this.savedLineHeight = null;
	}

}
