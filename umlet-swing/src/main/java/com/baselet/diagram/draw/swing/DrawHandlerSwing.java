package com.baselet.diagram.draw.swing;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import com.baselet.control.StringStyle;
import com.baselet.control.basics.Converter;
import com.baselet.control.basics.geom.DimensionDouble;
import com.baselet.control.basics.geom.PointDouble;
import com.baselet.control.constants.Constants;
import com.baselet.control.enums.AlignHorizontal;
import com.baselet.control.enums.Rotation;
import com.baselet.control.util.Utils;
import com.baselet.diagram.DiagramHandler;
import com.baselet.diagram.draw.DrawFunction;
import com.baselet.diagram.draw.DrawHandler;
import com.baselet.diagram.draw.helper.ColorOwn;
import com.baselet.diagram.draw.helper.Style;
import com.baselet.diagram.draw.swing.javascriptparser.JavascriptParserSwing;
import com.baselet.element.interfaces.GridElement;

public class DrawHandlerSwing extends DrawHandler {

    private Graphics2D g2;
    protected DiagramHandler handler;
    private boolean translate;
    private final GridElement gridElement;
    private AffineTransform originalTransform;

    public DrawHandlerSwing(GridElement gridElement) {
        super();
        this.gridElement = gridElement;
        javascriptCodeParser = new JavascriptParserSwing(this);
    }

    private double inBorderHorizontal(double width, double x) {
        return Math.min(gridElement.getRectangle().getWidth() - x - 1, width);
    }

    private double inBorderVertical(double height, double y) {
        return Math.min(gridElement.getRectangle().getHeight() - y - 1, height);
    }

    public void setHandler(DiagramHandler handler) {
        this.handler = handler;
        style = new Style();
        resetStyle();
    }

    public void setGraphics(Graphics g) {
        g2 = (Graphics2D) g;
    }

    private double getZoom() {
        return handler.getZoomFactor();
    }

    @Override
    public DimensionDouble textDimensionHelper(StringStyle singleLine) {
        boolean specialFontSize = style.getFontSize() != getDefaultFontSize();
        if (specialFontSize) {
            handler.getFontHandler().setFontSize(style.getFontSize());
        }
        DimensionDouble returnVal = handler.getFontHandler().getTextSize(singleLine, false);
        if (specialFontSize) {
            handler.getFontHandler().resetFontSize();
        }
        return returnVal;
    }

    @Override
    public double getDefaultFontSize() {
        return handler.getFontHandler().getFontSize(false);
    }

    @Override
    protected void applyRotation() {
    }

    @Override
    protected void resetRotation() {
    }

    /* DRAW METHODS - 保持不变 */
    @Override
    public void drawArc(double x, double y, double width, double height, double start, double extent, boolean open) {
        double xZoomed = x * getZoom() + HALF_PX;
        double yZoomed = y * getZoom() + HALF_PX;
        int arcType = open ? Arc2D.OPEN : Arc2D.PIE;
        addShape(new Arc2D.Double(xZoomed, yZoomed, inBorderHorizontal(width * getZoom(), xZoomed), inBorderVertical(height * getZoom(), yZoomed), start, extent, arcType));
    }

    @Override
    public void drawCircle(double x, double y, double radius) {
        double widthAndHeight = radius * 2;
        drawEllipse(x - radius, y - radius, widthAndHeight, widthAndHeight);
    }

    @Override
    public void drawEllipse(double x, double y, double width, double height) {
        double xZoomed = x * getZoom() + HALF_PX;
        double yZoomed = y * getZoom() + HALF_PX;
        addShape(new Ellipse2D.Double(xZoomed, yZoomed, inBorderHorizontal(width * getZoom(), xZoomed), inBorderVertical(height * getZoom(), yZoomed)));
    }

    @Override
    public void drawLines(PointDouble... points) {
        if (points.length > 0) {
            Path2D.Double path = new Path2D.Double();
            boolean first = true;
            boolean fillShape = false;
            int lastIdx = points.length - 1;
            for (int i = 0; i < points.length; i++) {
                PointDouble p = points[i];
                Double x = inBorderHorizontal(Double.valueOf(p.getX() * getZoom() + HALF_PX), 0);
                Double y = inBorderVertical(Double.valueOf(p.getY() * getZoom() + HALF_PX), 0);
                if (first) {
                    path.moveTo(x, y);
                    first = false;
                }
                else if (i == lastIdx && points[0].equals(points[lastIdx])) {
                    path.closePath();
                    fillShape = true;
                }
                else {
                    path.lineTo(x, y);
                }
            }
            addShape(path, fillShape);
        }
    }

    @Override
    public void drawRectangle(double x, double y, double width, double height) {
        double xZoomed = x * getZoom() + HALF_PX;
        double yZoomed = y * getZoom() + HALF_PX;
        addShape(new Rectangle.Double(xZoomed, yZoomed, inBorderHorizontal(width * getZoom(), xZoomed), inBorderVertical(height * getZoom(), yZoomed)));
    }

    @Override
    public void drawRectangleRound(double x, double y, double width, double height, double radius) {
        double rad = radius * 2 * getZoom();
        double xZoomed = x * getZoom() + HALF_PX;
        double yZoomed = y * getZoom() + HALF_PX;
        addShape(new RoundRectangle2D.Double(xZoomed, yZoomed, inBorderHorizontal(width * getZoom(), xZoomed), inBorderVertical(height * getZoom(), yZoomed), rad, rad));
    }

    @Override
    public void printHelper(StringStyle[] text, PointDouble point, AlignHorizontal align) {
        System.out.println("printHelper sizeof text is " + text.length);
        System.out.println("text[0]: " + text[0].getStringWithoutMarkup());
        if (getRotation() == Rotation.NONE) {
            // 正常绘制
            addText(new Text(text, point.x * getZoom(), point.y * getZoom(), align));
        } else {
            // 旋转绘制
            addRotatedText(text, point, align);
        }
    }

    // 添加旋转文字绘制方法
    private void addRotatedText(final StringStyle[] text, final PointDouble point, final AlignHorizontal align) {
        final Style styleAtDrawingCall = style.cloneFromMe();
        final Rotation currentRotation = getRotation();

        addDrawable(new DrawFunction() {
            @Override
            public void run() {
                drawRotatedText(styleAtDrawingCall, text, point, align, currentRotation);
            }
        });
    }

    private void drawRotatedText(Style style, StringStyle[] text, PointDouble point, AlignHorizontal align, Rotation rotation) {
        // System.out.println("=== drawRotatedText called ===");
        // System.out.println("BOX: " + gridElement.getRealSize().width + " X " + gridElement.getRealSize().height);
        // 保存当前变换
        AffineTransform savedTransform = g2.getTransform();

        try {
            // 计算文字位置（考虑缩放）
            double x = point.x * getZoom();
            double y = point.y * getZoom();
            double boxW = gridElement.getRealSize().width * getZoom();
            double boxH = gridElement.getRealSize().height * getZoom();

            // 计算文字尺寸
            handler.getFontHandler().setFontSize(style.getFontSize());
            DimensionDouble textSize = calculateTotalTextSize(text);
            double halfTextHeight = textSize.getHeight() / 2.0;
            double halfTextWidth = textSize.getWidth() / 2.0;
            // System.out.println("TEXT BLOCK W:" + textSize.getHeight() + " H:" + textSize.getWidth());

            // 计算文字的中心点
            double textCenterX = x;
            double textCenterY = y;
            double boxCenterX = boxW / 2.0;
            double boxCenterY = boxH / 2.0;

            // 使用复合变换：先移动到文字中心，旋转，再移回
            switch (rotation.getDegrees()) {
                case 90:
                    g2.translate(boxW, 0); // 左下角
                    g2.rotate(Math.toRadians(rotation.getDegrees())); // 旋转
                    x = boxCenterY;
                    y = boxCenterX + (y - boxCenterY);
                    break;
                case 180:
                    g2.translate(boxW, boxH); // 右下角
                    g2.rotate(Math.toRadians(rotation.getDegrees())); // 旋转
                    break;
                case 270:
                    g2.translate(0, boxH); // 左下角
                    g2.rotate(Math.toRadians(rotation.getDegrees())); // 旋转
                    x = boxCenterY;
                    y = boxCenterX + (y - boxCenterY);
                    break;
                default:
                    break;
            }

            // 绘制文字
            ColorOwn col = getOverlay().getForegroundColor() != null ? getOverlay().getForegroundColor() : style.getForegroundColor();
            g2.setColor(Converter.convert(col));
            g2.setFont(handler.getFontHandler().getFont());

            handler.getFontHandler().writeText(g2, text, x, y, align);

        } finally {
            // 恢复变换
            g2.setTransform(savedTransform);
            handler.getFontHandler().resetFontSize();
        }
    }

    private DimensionDouble calculateTotalTextSize(StringStyle[] text) {
        if (text == null || text.length == 0) {
            return new DimensionDouble(0, 0);
        }

        double maxWidth = 0;
        double totalHeight = 0;

        // 对比两种计算方法
        for (StringStyle line : text) {
            DimensionDouble lineSize = handler.getFontHandler().getTextSize(line, false);
            maxWidth = Math.max(maxWidth, lineSize.getWidth());
            totalHeight += lineSize.getHeight();
            System.out.println("单行高度: " + lineSize.getHeight());
        }

        // 获取字体度量行高
        java.awt.FontMetrics fontMetrics = g2.getFontMetrics(handler.getFontHandler().getFont());
        double metricLineHeight = fontMetrics.getHeight();
        double metricTotalHeight = text.length * metricLineHeight;

        //System.out.println("单行高度累计: " + totalHeight);
        //System.out.println("字体度量行高: " + metricLineHeight);
        //System.out.println("字体度量总高: " + metricTotalHeight);
        //System.out.println("差异: " + (metricTotalHeight - totalHeight));

        // 使用正确的字体度量高度
        return new DimensionDouble(maxWidth, metricTotalHeight);
    }

    protected void addShape(final Shape s) {
        addShape(s, true);
    }

    protected void addShape(final Shape s, final boolean fillShape) {
        final Style styleAtDrawingCall = style.cloneFromMe();
        addDrawable(new DrawFunction() {
            @Override
            public void run() {
                drawShape(styleAtDrawingCall, s, fillShape);
            }
        });
    }

    private void drawShape(Style style, Shape s, boolean fillShape) {
        if (fillShape) {
            // Shapes Background
            g2.setColor(Converter.convert(style.getBackgroundColor()));
            g2.fill(s);
        }

        if (translate) {
            double xTranslation = s.getBounds().x == 0 ? Constants.EXPORT_DISPLACEMENT : 0;
            double yTranslation = s.getBounds().y == 0 ? Constants.EXPORT_DISPLACEMENT : 0;
            g2.translate(xTranslation, yTranslation);
        }
        if (style.getLineWidth() > 0) {
            ColorOwn colOwn = getOverlay().getForegroundColor() != null ? getOverlay().getForegroundColor() : style.getForegroundColor();
            g2.setColor(Converter.convert(colOwn));
            g2.setStroke(Utils.getStroke(style.getLineType(), (float) style.getLineWidth()));
            g2.draw(s);
        }
    }

    protected void addText(final Text t) {
        final Style styleAtDrawingCall = style.cloneFromMe();
        addDrawable(new DrawFunction() {
            @Override
            public void run() {
                drawText(styleAtDrawingCall, t);
            }
        });
    }

    private void drawText(Style style, Text t) {
        ColorOwn col = getOverlay().getForegroundColor() != null ? getOverlay().getForegroundColor() : style.getForegroundColor();
        g2.setColor(Converter.convert(col));
        handler.getFontHandler().setFontSize(style.getFontSize());
        g2.setFont(handler.getFontHandler().getFont());
        handler.getFontHandler().writeText(g2, t.getText(), t.getX(), t.getY(), t.getHorizontalAlignment());
        handler.getFontHandler().resetFontSize();
    }

    public void setTranslate(boolean translate) {
        this.translate = translate;
    }
}


