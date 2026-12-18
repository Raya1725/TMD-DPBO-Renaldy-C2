/*****************************************
 * Filename : ShopDialog.java
 * Programmer : Renaldy Heryana
 * Date : xx-xx-xxxx
 * Email : renaldyheryana2@gmail.com
 * Deskripsi : Dialog toko berisi 3 item acak, saldo achievement, dan tombol beli.
 *
 *****************************************/
package view;

import intent.GameIntent;
import intent.GameIntentType;
import intent.ItemType;
import intent.OfferSnapshot;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * Dialog modal toko dalam permainan yang menampilkan 3 tawaran item acak,
 * saldo achievement pemain, dan tombol pembelian masing-masing item.
 *
 * <p>Data dibaca melalui {@link Supplier} dan {@link IntSupplier} sehingga kelas tampilan
 * tetap terisolasi dari objek {@code GameState} secara langsung.
 */
public class ShopDialog extends JDialog {
    private static final String DIALOG_TITLE = "Shop";
    private static final String TITLE_TEXT = "SHOP";
    private static final String BALANCE_PREFIX = "Achievement ";
    private static final int TITLE_HEIGHT = 16;
    private static final int BALANCE_HEIGHT = 12;
    private static final int TEXT_HEIGHT = 10;
    private static final int OFFER_COUNT = 3;
    private static final int CARD_GAP = 12;
    private static final int HEADER_SPACER_WIDTH = 24;
    private static final int BODY_PADDING_TOP = 14;
    private static final int BODY_PADDING_SIDE = 12;
    private static final int BODY_PADDING_BOTTOM = 12;
    private static final int ICON_SCALE = 1;

    private final BitMapFont font;
    private final Supplier<ArrayList<OfferSnapshot>> offerSupplier;
    private final IntSupplier balanceSupplier;
    private final Consumer<GameIntent> sender;
    private final JPanel body;
    private final JLabel balanceLabel;
    private Point pressPoint;

    /**
     * Membuat dialog toko modal yang terhubung dengan state permainan melalui supplier dan pengirim intent.
     *
     * <p>Kompleksitas Waktu: O(N), dengan N adalah jumlah item yang ditawarkan ({@value #OFFER_COUNT}).
     * Kompleksitas Memori: O(N) untuk membangun komponen kartu item di dalam dialog.
     *
     * @param owner           jendela induk pemilik dialog
     * @param font            font bitmap untuk merender seluruh teks judul, saldo, dan kartu item
     * @param offerSupplier   pemasok daftar snapshot item yang sedang dijual
     * @param balanceSupplier pemasok saldo achievement pemain saat ini
     * @param sender          pengirim {@link GameIntent} ke reducer
     */
    public ShopDialog(JFrame owner, BitMapFont font, Supplier<ArrayList<OfferSnapshot>> offerSupplier, IntSupplier balanceSupplier, Consumer<GameIntent> sender) {
        super(owner, DIALOG_TITLE, true);
        this.font = font;
        this.offerSupplier = offerSupplier;
        this.balanceSupplier = balanceSupplier;
        this.sender = sender;
        this.body = new JPanel(new GridLayout(1, OFFER_COUNT, CARD_GAP, 0));
        this.balanceLabel = new JLabel();
        setUndecorated(true);
        setResizable(false);
        FramePanel panel = new FramePanel();
        panel.setLayout(new BorderLayout());
        // Padding mengikuti ketebalan tepi gambar FramePanel agar konten tidak menimpa bingkai.
        panel.setBorder(BorderFactory.createEmptyBorder(FramePanel.ATAS, FramePanel.KIRI, FramePanel.BAWAH, FramePanel.KANAN));
        setContentPane(panel);
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(BODY_PADDING_TOP, BODY_PADDING_SIDE, BODY_PADDING_BOTTOM, BODY_PADDING_SIDE));
        panel.add(buildHeader(), BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        panel.add(buildBottom(), BorderLayout.SOUTH);
        installEscapeKey();
        installDrag(panel);
        refresh();
        pack();
        setLocationRelativeTo(owner);
    }

    // Menyusun header dengan spacer kiri penyeimbang tombol tutup kanan agar judul tetap tepat di tengah.
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel(new ImageIcon(font.renderText(TITLE_TEXT, TITLE_HEIGHT)));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(title, BorderLayout.CENTER);
        ImageButton closeX = new ImageButton(GameTheme.UI_ICON_CLOSE_X, "X", ICON_SCALE);
        closeX.addActionListener(e -> dispose());
        header.add(closeX, BorderLayout.EAST);
        header.add(Box.createHorizontalStrut(HEADER_SPACER_WIDTH), BorderLayout.WEST);
        return header;
    }

    // Menampilkan saldo achievement di sebelah tombol tutup agar pemain selalu melihat sisa poin.
    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        ImageButton close = new ImageButton(GameTheme.UI_BTN_CLOSE, GameTheme.UI_BTN_CLOSE_HOVER, GameTheme.UI_ICON_CLOSE_X, ICON_SCALE, "Close");
        close.addActionListener(e -> dispose());
        bottom.add(balanceLabel);
        bottom.add(close);
        return bottom;
    }

    // Memungkinkan dialog ditutup cepat melalui tombol ESC tanpa harus mengklik ikon silang.
    private void installEscapeKey() {
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // Dialog tanpa title bar (undecorated), sehingga mekanisme geser jendela harus ditangani manual.
    private void installDrag(JPanel panel) {
        MouseAdapter drag = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);
                pressPoint = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                super.mouseDragged(e);
                setLocation(e.getXOnScreen() - pressPoint.x, e.getYOnScreen() - pressPoint.y);
            }
        };
        panel.addMouseListener(drag);
        panel.addMouseMotionListener(drag);
    }

    // Seluruh kartu dibangun ulang dari data terbaru karena harga, saldo, dan status mampu-beli berubah tiap pembelian.
    private void refresh() {
        body.removeAll();
        balanceLabel.setIcon(new ImageIcon(font.renderText(BALANCE_PREFIX + balanceSupplier.getAsInt(), BALANCE_HEIGHT)));
        for (OfferSnapshot offer : offerSupplier.get()) {
            body.add(createCard(offer));
        }
        body.revalidate();
        body.repaint();
    }

    private JPanel createCard(OfferSnapshot offer) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.add(createItemButton(offer));
        card.add(createTextLabel(offer.getType().getLabel()));
        card.add(createTextLabel(String.valueOf(offer.getPrice())));
        return card;
    }

    // Tombol nonaktif otomatis digambar redup oleh Swing, jadi tidak perlu menyiapkan aset ikon redup terpisah.
    private JButton createItemButton(OfferSnapshot offer) {
        JButton button = new JButton(new ImageIcon(ImageLoader.load(offer.getType().getIconPath())));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setEnabled(offer.isAffordable());
        button.addActionListener(e -> buy(offer.getType()));
        return button;
    }

    private JLabel createTextLabel(String text) {
        JLabel label = new JLabel(new ImageIcon(font.renderText(text, TEXT_HEIGHT)));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    // Kirim intent pembelian ke reducer lalu segera segarkan tampilan harga dan saldo di dialog.
    private void buy(ItemType type) {
        sender.accept(new GameIntent(GameIntentType.BUY_ITEM, type));
        refresh();
    }
}
