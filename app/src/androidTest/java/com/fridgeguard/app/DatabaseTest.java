
package com.fridgeguard.app;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.fridgeguard.app.database.FridgeDBHelper;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.database.dao.ShoppingDAO;
import com.fridgeguard.app.model.User;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.model.ShoppingItem;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.utils.DateUtils;
import com.fridgeguard.app.utils.PasswordUtils;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseTest {

    private UserDAO userDAO;
    private ProductDAO productDAO;
    private ShoppingDAO shoppingDAO;
    private SessionManager sessionManager;
    private SQLiteDatabase db;

    private String usernameA;
    private String usernameB;

    private static final String PASSWORD = "Test123456";

    @Before
    public void setUp() {

        Context context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        userDAO = new UserDAO(context);
        productDAO = new ProductDAO(context);
        shoppingDAO = new ShoppingDAO(context);
        sessionManager = new SessionManager(context);

        db = FridgeDBHelper.getInstance(context)
                .getWritableDatabase();

        usernameA = "test_a_" + UUID.randomUUID();
        usernameB = "test_b_" + UUID.randomUUID();
    }

    @After
    public void tearDown() {

        // Chi xoa tai khoan do test tao ra
        db.delete(
                "users",
                "username IN (?, ?)",
                new String[]{usernameA, usernameB}
        );
    }

    private long registerA() {

        long id = userDAO.register(
                "Nguyen Hang",
                usernameA,
                PASSWORD
        );

        assertTrue(id > 0);

        return id;
    }

    private long registerB() {

        long id = userDAO.register(
                "Test User B",
                usernameB,
                PASSWORD
        );

        assertTrue(id > 0);

        return id;
    }

    // TC01: Dang ky thanh cong
    @Test
    public void testRegisterSuccess() {

        long userId = registerA();

        User user = userDAO.getUserById(userId);

        assertNotNull(user);
        assertEquals(usernameA, user.getUsername());
    }

    // TC02: Khong cho trung ten dang nhap
    @Test
    public void testDuplicateUsername() {

        registerA();

        long duplicateId = userDAO.register(
                "Another User",
                usernameA,
                PASSWORD
        );

        assertEquals(-1L, duplicateId);
    }

    // TC03: Dang nhap dung mat khau
    @Test
    public void testLoginSuccess() {

        long userId = registerA();

        User user = userDAO.login(
                usernameA, PASSWORD
        );

        assertNotNull(user);
        assertEquals(userId, user.getId());
    }

    // TC04: Dang nhap sai mat khau
    @Test
    public void testLoginWrongPassword() {

        registerA();

        User user = userDAO.login(
                usernameA, "WrongPassword"
        );

        assertNull(user);
    }

    // TC05: Mat khau duoc bam
    @Test
    public void testPasswordHash() {

        String hash1 =
                PasswordUtils.hashPassword(PASSWORD);

        String hash2 =
                PasswordUtils.hashPassword(PASSWORD);

        assertNotEquals(PASSWORD, hash1);
        assertNotEquals(hash1, hash2);

        assertTrue(
                PasswordUtils.verifyPassword(
                        PASSWORD, hash1
                )
        );

        assertFalse(
                PasswordUtils.verifyPassword(
                        "WrongPassword", hash1
                )
        );
    }

    // TC06: Doi mat khau
    @Test
    public void testChangePassword() {

        long userId = registerA();

        assertFalse(
                userDAO.changePassword(
                        userId,
                        "WrongPassword",
                        "NewPassword123"
                )
        );

        assertTrue(
                userDAO.changePassword(
                        userId,
                        PASSWORD,
                        "NewPassword123"
                )
        );

        assertNull(
                userDAO.login(usernameA, PASSWORD)
        );

        assertNotNull(
                userDAO.login(
                        usernameA,
                        "NewPassword123"
                )
        );
    }

    // TC07: Tao du lieu mau khi dang ky
    @Test
    public void testSampleData() {

        long userId = registerA();

        assertEquals(
                8,
                productDAO.getActiveProducts(userId).size()
        );

        userDAO.login(usernameA, PASSWORD);

        // Dang nhap lai khong tao them du lieu mau
        assertEquals(
                8,
                productDAO.getActiveProducts(userId).size()
        );
    }

    // TC08: Cach ly du lieu hai tai khoan
    @Test
    public void testUserIsolation() {

        long userA = registerA();
        long userB = registerB();

        Product product = productDAO
                .getActiveProducts(userA)
                .get(0);

        assertEquals(
                userA, product.getUserId()
        );

        assertNull(
                productDAO.getById(
                        userB, product.getId()
                )
        );

        assertFalse(
                productDAO.markConsumed(
                        userB, product.getId()
                )
        );

        assertFalse(
                productDAO.deletePermanently(
                        userB, product.getId()
                )
        );

        assertEquals(
                8,
                productDAO.getActiveProducts(userA).size()
        );

        assertEquals(
                8,
                productDAO.getActiveProducts(userB).size()
        );
    }

    // TC09: Kiem tra phien dang nhap
    @Test
    public void testSession() {

        long userId = registerA();

        long previousUser =
                sessionManager.getCurrentUserId();

        try {

            sessionManager.createSession(userId);

            assertTrue(sessionManager.isLoggedIn());

            assertEquals(
                    userId,
                    sessionManager.getCurrentUserId()
            );

            sessionManager.logout();

            assertFalse(sessionManager.isLoggedIn());

            assertEquals(
                    SessionManager.NO_USER,
                    sessionManager.getCurrentUserId()
            );

        } finally {

            // Khoi phuc phien cu sau khi test
            if (previousUser > 0) {
                sessionManager.createSession(previousUser);
            } else {
                sessionManager.logout();
            }
        }
    }

    // TC10: Kiem tra moc han su dung
    @Test
    public void testExpiryStatus() {

        String today = DateUtils.today();

        assertEquals(
                DateUtils.EXPIRED,
                DateUtils.getExpiryStatus(
                        DateUtils.addDays(today, -1)
                )
        );

        assertEquals(
                DateUtils.EXPIRING_SOON,
                DateUtils.getExpiryStatus(today)
        );

        assertEquals(
                DateUtils.EXPIRING_SOON,
                DateUtils.getExpiryStatus(
                        DateUtils.addDays(today, 3)
                )
        );

        assertEquals(
                DateUtils.FRESH,
                DateUtils.getExpiryStatus(
                        DateUtils.addDays(today, 4)
                )
        );
    }

    // TC11: Kiem tra ngay khong hop le
    @Test
    public void testInvalidDate() {

        assertFalse(
                DateUtils.isValidDate("2026-02-30")
        );

        assertFalse(
                DateUtils.isValidDateRange(
                        "2026-12-20",
                        "2026-12-19"
                )
        );

        assertTrue(
                DateUtils.isValidDateRange(
                        "2026-12-20",
                        "2026-12-20"
                )
        );
    }

    // TC12: So luong bang 0 chuyen sang CONSUMED
    @Test
    public void testConsumedStatus() {

        long userId = registerA();

        Product product = productDAO
                .getActiveProducts(userId)
                .get(0);

        assertTrue(
                productDAO.updateQuantity(
                        userId,
                        product.getId(),
                        0
                )
        );

        Product updated = productDAO.getById(
                userId, product.getId()
        );

        assertNotNull(updated);

        assertEquals(
                Product.CONSUMED,
                updated.getStatus()
        );

        assertEquals(
                0.0,
                updated.getQuantity(),
                0.0001
        );

        assertNotNull(updated.getEndedAt());

        assertEquals(
                7,
                productDAO.getActiveProducts(userId).size()
        );

        assertEquals(
                1,
                productDAO.getHistory(userId).size()
        );
    }

    // TC13: Khong cho so luong am
    @Test
    public void testNegativeQuantity() {

        long userId = registerA();

        Product product = productDAO
                .getActiveProducts(userId)
                .get(0);

        assertFalse(
                productDAO.updateQuantity(
                        userId,
                        product.getId(),
                        -5
                )
        );
    }

    // TC14: Chuyen ngan giu nguyen han su dung
    @Test
    public void testMoveCategory() {

        long userId = registerA();

        Product product = productDAO
                .getByCategory(userId, Product.COOL)
                .get(0);

        String oldExpiry = product.getExpireDate();

        assertTrue(
                productDAO.moveCategory(
                        userId,
                        product.getId(),
                        Product.FREEZER
                )
        );

        Product updated = productDAO.getById(
                userId, product.getId()
        );

        assertEquals(
                Product.FREEZER,
                updated.getCategory()
        );

        assertEquals(
                oldExpiry,
                updated.getExpireDate()
        );
    }

    // TC15: Cach ly danh sach mua sam
    @Test
    public void testShoppingIsolation() {

        long userA = registerA();
        long userB = registerB();

        ShoppingItem item = new ShoppingItem();

        item.setUserId(userA);
        item.setIngredientId("egg");
        item.setName("Trung ga");
        item.setCategory(Product.COOL);
        item.setQuantity(6);
        item.setUnit("qua");

        long itemId = shoppingDAO.insert(item);

        assertTrue(itemId > 0);

        assertEquals(
                1,
                shoppingDAO.getAll(userA).size()
        );

        assertEquals(
                0,
                shoppingDAO.getAll(userB).size()
        );

        assertNull(
                shoppingDAO.getById(userB, itemId)
        );

        assertFalse(
                shoppingDAO.delete(userB, itemId)
        );
    }
}
