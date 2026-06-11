package test.lab.client.gui;

import main_classes.Dragon;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DragonCanvas extends JPanel implements LocaleManager.LocaleChangeListener {
    private final LocaleManager localeManager;
    private final SelectionListener selectionListener;
    private final Timer animationTimer;
    private final Map<Long, Shape> dragonShapes = new HashMap<Long, Shape>();
    private List<Dragon> dragons = new ArrayList<Dragon>();
    private Dragon selectedDragon;
    private double phase;

    public DragonCanvas(LocaleManager localeManager, SelectionListener selectionListener) {
        this.localeManager = localeManager;
        this.selectionListener = selectionListener;
        this.localeManager.addListener(this);
        setBackground(Color.WHITE);
        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                handleClick(event);
            }
        });
        animationTimer = new Timer(40, event -> {
            phase += 0.12;
            repaint();
        });
        animationTimer.start();
    }

    public void setDragons(List<Dragon> dragons) {
        this.dragons = dragons == null ? new ArrayList<Dragon>() : new ArrayList<Dragon>(dragons);
        repaint();
    }

    public void setSelectedDragon(Dragon dragon) {
        this.selectedDragon = dragon;
        repaint();
    }

    @Override
    public void localeChanged(Locale newLocale) {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawBackground(g);
            dragonShapes.clear();
            if (dragons.isEmpty()) {
                drawCenteredText(g, localeManager.text("visual.empty"));
                return;
            }
            Bounds bounds = calculateBounds();
            for (Dragon dragon : dragons) {
                drawDragon(g, dragon, bounds);
            }
            drawHint(g);
        } finally {
            g.dispose();
        }
    }

    private void drawBackground(Graphics2D g) {
        g.setColor(new Color(246, 248, 250));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(220, 226, 232));
        for (int x = 0; x < getWidth(); x += 50) {
            g.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += 50) {
            g.drawLine(0, y, getWidth(), y);
        }
    }

    private void drawDragon(Graphics2D g, Dragon dragon, Bounds bounds) {
        if (dragon == null || dragon.getCoordinates() == null || dragon.getId() == null) {
            return;
        }
        double xValue = dragon.getCoordinates().getX() == null ? 0.0 : dragon.getCoordinates().getX();
        double yValue = dragon.getCoordinates().getY() == null ? 0.0 : dragon.getCoordinates().getY();
        int width = Math.max(getWidth(), 1);
        int height = Math.max(getHeight(), 1);
        int margin = 70;
        double x = margin + bounds.xRatio(xValue) * Math.max(1, width - 2 * margin);
        double y = height - margin - bounds.yRatio(yValue) * Math.max(1, height - 2 * margin);
        double baseSize = 24.0 + Math.min(70.0, Math.log10(Math.max(10.0, dragon.getWeight())) * 9.0 + dragon.getAge() * 0.35);
        double pulse = 1.0 + 0.10 * Math.sin(phase + dragon.getId());
        double size = baseSize * pulse;
        Color ownerColor = colorForOwner(dragon.getOwnerLogin());
        boolean selected = selectedDragon != null && dragon.getId().equals(selectedDragon.getId());

        Ellipse2D body = new Ellipse2D.Double(x - size / 2, y - size / 3, size, size * 0.70);
        dragonShapes.put(dragon.getId(), body);

        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, selected ? 0.95f : 0.78f));
        g.setColor(ownerColor);
        g.fill(body);

        Polygon leftWing = new Polygon();
        leftWing.addPoint((int) (x - size * 0.10), (int) (y - size * 0.12));
        leftWing.addPoint((int) (x - size * 0.90), (int) (y - size * 0.55 - 8 * Math.sin(phase)));
        leftWing.addPoint((int) (x - size * 0.35), (int) (y + size * 0.08));
        g.fill(leftWing);

        Polygon rightWing = new Polygon();
        rightWing.addPoint((int) (x + size * 0.10), (int) (y - size * 0.12));
        rightWing.addPoint((int) (x + size * 0.90), (int) (y - size * 0.55 + 8 * Math.sin(phase)));
        rightWing.addPoint((int) (x + size * 0.35), (int) (y + size * 0.08));
        g.fill(rightWing);

        g.setColor(ownerColor.darker());
        g.fill(new Ellipse2D.Double(x + size * 0.30, y - size * 0.43, size * 0.35, size * 0.35));
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(Color.DARK_GRAY);
        g.setStroke(new BasicStroke(selected ? 3.0f : 1.5f));
        g.draw(body);
        if (selected) {
            g.setColor(Color.BLACK);
            g.draw(new Rectangle2D.Double(x - size, y - size * 0.85, size * 2, size * 1.55));
        }
        g.setFont(getFont().deriveFont(11f));
        g.drawString(dragon.getName() == null ? "" : dragon.getName(), (int) (x - size / 2), (int) (y + size * 0.75));
    }

    private void handleClick(MouseEvent event) {
        for (Dragon dragon : dragons) {
            if (dragon == null || dragon.getId() == null) {
                continue;
            }
            Shape shape = dragonShapes.get(dragon.getId());
            if (shape != null && shape.contains(event.getPoint())) {
                selectedDragon = dragon;
                repaint();
                if (selectionListener != null) {
                    selectionListener.dragonSelected(dragon, event.getClickCount());
                }
                return;
            }
        }
    }

    private Bounds calculateBounds() {
        double minX = 0.0;
        double maxX = 155.0;
        double minY = 0.0;
        double maxY = 1.0;
        boolean firstY = true;
        for (Dragon dragon : dragons) {
            if (dragon == null || dragon.getCoordinates() == null) {
                continue;
            }
            Double x = dragon.getCoordinates().getX();
            Integer y = dragon.getCoordinates().getY();
            if (x != null) {
                minX = Math.min(minX, x);
                maxX = Math.max(maxX, x);
            }
            if (y != null) {
                if (firstY) {
                    minY = y;
                    maxY = y;
                    firstY = false;
                } else {
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (Math.abs(maxY - minY) < 1.0) {
            maxY = minY + 1.0;
        }
        if (Math.abs(maxX - minX) < 1.0) {
            maxX = minX + 1.0;
        }
        return new Bounds(minX, maxX, minY, maxY);
    }

    private void drawHint(Graphics2D g) {
        g.setColor(new Color(40, 45, 52));
        g.setFont(getFont().deriveFont(12f));
        g.drawString(localeManager.text("visual.hint"), 14, getHeight() - 14);
    }

    private void drawCenteredText(Graphics2D g, String text) {
        g.setColor(Color.GRAY);
        FontMetrics metrics = g.getFontMetrics();
        int x = (getWidth() - metrics.stringWidth(text)) / 2;
        int y = getHeight() / 2;
        g.drawString(text, Math.max(10, x), y);
    }

    private Color colorForOwner(String owner) {
        int hash = owner == null ? 0 : owner.hashCode();
        float hue = (Math.abs(hash) % 360) / 360.0f;
        return Color.getHSBColor(hue, 0.55f, 0.88f);
    }

    /** Событие выбора объекта на canvas. */
    public interface SelectionListener {
        void dragonSelected(Dragon dragon, int clickCount);
    }

    private static class Bounds {
        private final double minX;
        private final double maxX;
        private final double minY;
        private final double maxY;

        Bounds(double minX, double maxX, double minY, double maxY) {
            this.minX = minX;
            this.maxX = maxX;
            this.minY = minY;
            this.maxY = maxY;
        }

        double xRatio(double value) {
            return clamp((value - minX) / (maxX - minX));
        }

        double yRatio(double value) {
            return clamp((value - minY) / (maxY - minY));
        }

        private static double clamp(double value) {
            return Math.max(0.0, Math.min(1.0, value));
        }
    }
}
