package Testcases.Railway;
import Common.Constant.Constant;
import PageObject.Railway.*;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class LoginTest {

    static ExtentReports extent;
    ExtentTest test;

    @BeforeSuite
    public void setupReport() {
        extent = new ExtentReports();
        ExtentSparkReporter spark = new ExtentSparkReporter("report.html");
        extent.attachReporter(spark);
    }

    @AfterSuite
    public void tearDownReport() {
        extent.flush();
    }

    @BeforeMethod
    public void beforeMethod(){
        System.out.println("Pre-condition");
        Constant.WEBDRIVER = new ChromeDriver();
        Constant.WEBDRIVER.manage().window().maximize();
    }

    @AfterMethod
    public void afterMethod(){
        System.out.println("Post-condition");
        Constant.WEBDRIVER.quit();
    }

    @Test
    public void TC01(){
        test = extent.createTest("TC01", "User can log into Railway with valid username and password");
        System.out.println("TC01 - User can log into Railway with valid username and password");
        HomePage homePage   = new HomePage();
        homePage.open();

        LoginPage loginPage = homePage.gotoLoginPage();

        String actualMsg = loginPage.login(Constant.USERNAME, Constant.PASSWORD).getWelcomeMessage();
        String expectedMsg = "Welcome " + Constant.USERNAME;

        Assert.assertEquals(actualMsg, expectedMsg, "Welcome message is not displayed as expected");
    }

    @Test
    public void TC02() {
        test = extent.createTest("TC02", "User can't login with blank 'Username' textbox");
        System.out.println("TC02-User can't login with blank 'Username' textbox");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login("", Constant.PASSWORD);
        String actualErrorMsg = loginPage.getLblLoginErrorMsg().getText();
        String expectedErrorMsg = "There was a problem with your login and/or errors exist in your form.";
        Assert.assertEquals(actualErrorMsg, expectedErrorMsg, "Error message is not displayed as expected");
    }

    @Test
    public void TC03() throws InterruptedException {
        test = extent.createTest("TC03", "User cannot log into Railway with invalid password");
        System.out.println("TC03-User cannot log into Railway with invalid password");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, "invalidPassword");
        String actualErrorMsg = loginPage.getLblLoginErrorMsg().getText();
        String expectedErrorMsg = "There was a problem with your login and/or errors exist in your form.";
        Assert.assertEquals(actualErrorMsg, expectedErrorMsg, "Error message is not displayed as expected");
        Thread.sleep(100);
    }

    @Test
    public void TC04() throws InterruptedException {
        test = extent.createTest("TC04", "Login page displays when un-logged User clicks on 'Book ticket' tab");
        System.out.println("TC04 - Login page displays when un-logged User clicks on 'Book ticket' tab");
        HomePage homePage = new HomePage();
        homePage.open();

        if (!homePage.isUserLoggedIn()) {
            homePage.gotoLoginPage();
        }
        homePage.gotoBookTicketPage();
        // Kiểm tra xem trang đăng nhập có hiển thị không
        boolean isLoginPageDisplayed = true;
        try {
            WebElement usernameTextbox = Constant.WEBDRIVER.findElement(By.id("username"));
            WebElement passwordTextbox = Constant.WEBDRIVER.findElement(By.id("password"));
            WebElement loginButton = Constant.WEBDRIVER.findElement(By.xpath("//input[@value='login']"));

            isLoginPageDisplayed = usernameTextbox.isDisplayed() && passwordTextbox.isDisplayed() && loginButton.isDisplayed();
        }
        catch (NoSuchElementException e) {
            // Nếu không tìm thấy các phần tử của trang đăng nhập, thì trang không hiển thị
            isLoginPageDisplayed = false;
        }
        // Kiểm tra xem trang đăng nhập có hiển thị sau khi nhấn vào tab "Book ticket" không
        Assert.assertFalse(isLoginPageDisplayed, "Login page is not displayed when un-logged User clicks on 'Book ticket' tab");
        Thread.sleep(100);
    }

    @Test
    public void TC05() throws InterruptedException {
        test = extent.createTest("TC05", "System shows message when user enters wrong password several times");
        System.out.println("TC05 - System shows message when user enters wrong password several times");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        for (int i = 0; i < 4; i++) {
            loginPage.login(Constant.USERNAME, "invalidPassword");
        }
        loginPage.login(Constant.USERNAME, "invalidPassword");
        String actualErrorMsg = loginPage.getLblLoginErrorMsg().getText();
        String expectedErrorMsg = "You have used 4 out of 5 login attempts. After all 5 have been used, you will be unable to login for 15 minutes.";
        Assert.assertEquals(actualErrorMsg, expectedErrorMsg, "Error message is not displayed as expected");
        Thread.sleep(100);
    }

    @Test
    public void TC06() throws InterruptedException {
        test = extent.createTest("TC06", "Additional pages display once user logged in");
        System.out.println("TC06 - Additional pages display once user logged in");
        HomePage homePage = new HomePage();
        homePage.open();
        
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        
        // Verify "My ticket", "Change password" and "Logout" tabs are displayed after login
        boolean myTicketTabDisplayed = false;
        boolean changePasswordTabDisplayed = false;
        boolean logoutTabDisplayed = false;
        
        try {
            WebElement myTicketTab = Constant.WEBDRIVER.findElement(By.xpath("//div[@id='menu']//a[@href='/Page/ManageTicket.cshtml']"));
            myTicketTabDisplayed = myTicketTab.isDisplayed();
        } catch (NoSuchElementException e) {
            myTicketTabDisplayed = false;
        }
        
        try {
            WebElement changePasswordTab = Constant.WEBDRIVER.findElement(By.xpath("//div[@id='menu']//a[@href='/Account/ChangePassword.cshtml']"));
            changePasswordTabDisplayed = changePasswordTab.isDisplayed();
        } catch (NoSuchElementException e) {
            changePasswordTabDisplayed = false;
        }
        
        try {
            WebElement logoutTab = Constant.WEBDRIVER.findElement(By.xpath("//div[@id='menu']//a[@href='/Account/Logout']"));
            logoutTabDisplayed = logoutTab.isDisplayed();
        } catch (NoSuchElementException e) {
            logoutTabDisplayed = false;
        }
        
        Assert.assertTrue(myTicketTabDisplayed, "'My ticket' tab is not displayed after login");
        Assert.assertTrue(changePasswordTabDisplayed, "'Change password' tab is not displayed after login");
        Assert.assertTrue(logoutTabDisplayed, "'Logout' tab is not displayed after login");
        
        // Click "My ticket" tab and verify user is directed to My ticket page
        MyTicketPage myTicketPage = homePage.gotoMyTicketPage();
        boolean myTicketPageDisplayed = false;
        try {
            WebElement lblManageTicket = Constant.WEBDRIVER.findElement(By.xpath("//*[@id='content']/h1"));
            myTicketPageDisplayed = lblManageTicket.isDisplayed();
        } catch (NoSuchElementException e) {
            myTicketPageDisplayed = false;
        }
        Assert.assertTrue(myTicketPageDisplayed, "User is not directed to My ticket page when clicking 'My ticket' tab");
        
        // Click "Change password" tab and verify user is directed to Change password page
        ChangePasswordPage changePasswordPage = homePage.gotoChangePasswordPage();
        boolean changePasswordPageDisplayed = false;
        try {
            WebElement changePasswordButton = Constant.WEBDRIVER.findElement(By.xpath("//input[@value='Change Password']"));
            changePasswordPageDisplayed = changePasswordButton.isDisplayed();
        } catch (NoSuchElementException e) {
            changePasswordPageDisplayed = false;
        }
        Assert.assertTrue(changePasswordPageDisplayed, "User is not directed to Change password page when clicking 'Change password' tab");
        
        Thread.sleep(3000);
    }

    @Test
    public void TC07() {
        test = extent.createTest("TC07", "User can create new account");
        System.out.println("User can create new account");
        HomePage homePage = new HomePage().open();
        RegisterPage registerPage = homePage.gotoRegisterPage();
        // change new email before run
        String actualMsg =  registerPage.register("duct9m@gmail.com","Ductm@123","Ductm@123","123456789").getWelcomeRegisterMsg();
        String expectedMsg =  "Thank you for registering your account";
        Assert.assertEquals(actualMsg, expectedMsg, "Error message is not displayed as expected.");
    }

    @Test
    public void TC08() throws InterruptedException {
        test = extent.createTest("TC08", "User can't login with an account hasn't been activated");
        System.out.println("TC08 - User can't login with an account hasn't been activated");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.getTxtUsername().sendKeys("invaliduser@gmail.com");
        loginPage.getTxtPassword().sendKeys("invalid password");
        loginPage.getBtnLogin().click();
        String actualErrorMsg = loginPage.getLblLoginErrorMsg().getText();
        String expectedErrorMsg = "Invalid username or password. Please try again.";
        Assert.assertEquals(actualErrorMsg, expectedErrorMsg, "Error message is not displayed as expected");
        Thread.sleep(10000);
    }

    @Test
    public void TC09() throws InterruptedException {
        test = extent.createTest("TC09", "User can change password");
        System.out.println("TC09 - User can change password");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.getTxtUsername().sendKeys(Constant.USERNAME);
        loginPage.getTxtPassword().sendKeys(Constant.PASSWORD);
        loginPage.getBtnLogin().click();
        ChangePasswordPage changePasswordPage = homePage.gotoChangePasswordPage();
        changePasswordPage.getTxtCurrentPassword().sendKeys(Constant.PASSWORD);
        changePasswordPage.getTxtNewPassword().sendKeys(Constant.NEW_PASSWORD);
        changePasswordPage.getTxtConfirmPassword().sendKeys(Constant.NEW_PASSWORD);
        changePasswordPage.getBtnChangePassword().click();
        String actualSuccessMsg = changePasswordPage.getLblChangePasswordErrorMsg().getText();
        String expectedSuccessMsg = "Your password has been updated";
        Assert.assertEquals(actualSuccessMsg,expectedSuccessMsg,"Success message is not displayed as expected");
        Thread.sleep(300);
    }

    @Test
    public void TC10() throws InterruptedException {
        test = extent.createTest("TC10", "User can't create account with Confirm password is not the same with Password");
        System.out.println("TC10 - User can't create account with Confirm password is not the same with Password");
        HomePage homePage = new HomePage();
        homePage.open();
        RegisterPage registerPage = homePage.gotoRegisterPage();
        registerPage.enterEmail().sendKeys("ductm2004@gmail.com");
        registerPage.enterPassword().sendKeys(Constant.NEW_PASSWORD);
        registerPage.enterConfirmPassword().sendKeys("Ductm@123456");
        registerPage.enterPersonalID().sendKeys("123456789");
        registerPage.getbtnRegister().submit();
        String actualSuccessMsg = registerPage.getLblRegisterErrorMsg().getText();
        String expectedSuccessMsg = "There're errors in the form. Please correct the errors and try again.";
        Assert.assertEquals(actualSuccessMsg, expectedSuccessMsg, "Success message is not displayed as expected");
        Thread.sleep(100);
    }

    @Test
    public void TC11() {
        test = extent.createTest("TC11", "User can't create account while password and PID fields are empty");
        System.out.println("TC11 - User can't create account while password and PID fields are empty");
        HomePage homePage = new HomePage();
        homePage.open();
        RegisterPage registerPage = homePage.gotoRegisterPage();
        registerPage.enterEmail().sendKeys("duct@gmail.com");
        registerPage.enterPersonalID().sendKeys("");
        registerPage.getbtnRegister().submit();
        String actualSuccessMsg = registerPage.getLblRegisterErrorMsg().getText();
        String expectedSuccessMsg = "There're errors in the form. Please correct the errors and try again.";
        Assert.assertEquals(actualSuccessMsg, expectedSuccessMsg, "Error message is not displayed as expected");
        
        String actualPasswordLengthMsg = registerPage.getLblPasswordLengthErrorMsg().getText();
        String expectedPasswordLengthMsg = "Invalid password length.";
        Assert.assertEquals(actualPasswordLengthMsg, expectedPasswordLengthMsg, "Invalid password length message is not displayed as expected");

        String actualIdLengthMsg = registerPage.getLblIdLengthErrorMsg().getText();
        String expectedIdLengthMsg = "Invalid ID length.";
        Assert.assertEquals(actualIdLengthMsg, expectedIdLengthMsg, "Invalid ID length message is not displayed as expected");
    }

    @Test
    public void TC12() {
        test = extent.createTest("TC12", "Errors display when password reset token is blank");
        System.out.println("TC12 - Errors display when password reset token is blank");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        ForgotPasswordPage forgotPasswordPage = loginPage.gotoForgotPasswordPage();
        forgotPasswordPage.getTxtEmailAddress().sendKeys("duc@gmail.com");
        forgotPasswordPage.getBtnSendInstructors().submit();
        String pageSource = Constant.WEBDRIVER.getPageSource();

        if (pageSource.contains("Mailbox unavailable") ||
                pageSource.contains("Server Error") ||
                pageSource.contains("smtp username is not allowed to send")) {
            Assert.assertTrue(false,
                    "Error page displays after clicking 'Send Instructions'. Cannot continue TC12.");
            return;
        }
        ChangePasswordPage changePasswordPage = homePage.gotoChangePasswordPage();
        boolean managePasswordIsDisplay = true;
        try {
            WebElement changePasswordButton = Constant.WEBDRIVER.findElement(By.xpath("//input[@value='Change Password']"));
            managePasswordIsDisplay = changePasswordButton.isDisplayed();
        } catch (NoSuchElementException e) {
            managePasswordIsDisplay = false;
        }
        Assert.assertTrue(managePasswordIsDisplay, "Could not reset password. Please correct the errors and try again.");
        changePasswordPage.getTxtCurrentPassword().sendKeys(Constant.PASSWORD);
        changePasswordPage.getTxtNewPassword().sendKeys("a@A87654321");
        changePasswordPage.getTxtConfirmPassword().sendKeys("a@A87654321");
        changePasswordPage.getBtnChangePassword().click();
        String actualSuccessMsg = changePasswordPage.getLblChangePasswordErrorMsg().getText();
        String expectedSuccessMsg = "Could not reset password. Please correct the errors and try again.";
        Assert.assertEquals(actualSuccessMsg, expectedSuccessMsg, "Error message is not displayed as expected");
    }

    @Test
    public void TC13(){
        test = extent.createTest("TC13", "Errors display if password and confirm password don't match when resetting password");
        System.out.println("TC13 - Errors display if password and confirm password don't match when resetting password");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        ForgotPasswordPage forgotPasswordPage = homePage.gotoForgotPasswordPage();
        forgotPasswordPage.getTxtEmailAddress().sendKeys("duc@gmail.com");
        forgotPasswordPage.getBtnSendInstructors().submit();
        String pageSource = Constant.WEBDRIVER.getPageSource();

        if (pageSource.contains("Mailbox unavailable") ||
                pageSource.contains("Server Error") ||
                pageSource.contains("smtp username is not allowed to send")) {
            Assert.assertTrue(false,
                    "Error page displays after clicking 'Send Instructions'. Cannot continue TC13.");
            return;
        }
        ChangePasswordPage changePasswordPage = homePage.gotoChangePasswordPage();
        boolean managePasswordIsDisplay = true;
        try {
            WebElement changePasswordButton = Constant.WEBDRIVER.findElement(By.xpath("//input[@value='Change Password']"));
            managePasswordIsDisplay = changePasswordButton.isDisplayed();
        } catch (NoSuchElementException e) {
            managePasswordIsDisplay = false;
        }

        Assert.assertTrue(managePasswordIsDisplay, "Could not reset password. Please correct the errors and try again.");

        changePasswordPage.getTxtCurrentPassword().sendKeys("12345678");
        changePasswordPage.getTxtNewPassword().sendKeys("23456789");
        changePasswordPage.getTxtConfirmPassword().sendKeys("123456789");
        changePasswordPage.getBtnChangePassword().click();

        String actualGeneralErrorMsg = changePasswordPage.getLblChangePasswordErrorMsg().getText();
        String expectedGeneralErrorMsg = "Could not reset password. Please correct the errors and try again.";
        Assert.assertEquals(actualGeneralErrorMsg, expectedGeneralErrorMsg, "Error message is not displayed as expected");

        String actualFieldErrorMsg = changePasswordPage.getLblConfirmPasswordErrorMsg().getText();
        String expectedFieldErrorMsg = "The password confirmation did not match the new password.";
        Assert.assertTrue(actualFieldErrorMsg.contains(expectedFieldErrorMsg), "Field-level error message is not displayed as expected");
    }
    @Test
    public void TC14() {
        test = extent.createTest("TC14", "User can book 1 ticket at a time");
        System.out.println("TC14 - User can book 1 ticket at a time");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.NEW_PASSWORD);
        BookTicketPage bookTicketPage = homePage.gotoBookTicketPage();
        // Lấy ngày hiện tại và cộng thêm 4 ngày
        LocalDate currentDate = LocalDate.now().plusDays(4);
        String departDate = currentDate.format(DateTimeFormatter.ofPattern("M/d/yyyy"));
        bookTicketPage.selectDepartDate(departDate);
        bookTicketPage.selectDepartFrom("Sài Gòn");
        bookTicketPage.selectArriveStation("Nha Trang");
        bookTicketPage.selectSeatType("Soft bed with air conditioner");
        bookTicketPage.selectTicketAmount("1");
        bookTicketPage.clickBookTicketButton();
        // Kiểm tra thông báo thành công
        String expectedMsg = "Ticket booked successfully!";
        String actualMsg = bookTicketPage.getLblBookTicketSuccessMsg().getText();
        Assert.assertEquals(actualMsg, expectedMsg, "Success message doesn't match");
        // Kiểm tra thông tin đặt vé
        List<String> bookingInfo = bookTicketPage.getBookingInformation();
        String expectedDepartDate = currentDate.format(DateTimeFormatter.ofPattern("M/d/yyyy"));
        List<String> expectedInfo = Arrays.asList("Sài Gòn", "Nha Trang", "Soft bed with air conditioner", expectedDepartDate, "1");
        Assert.assertEquals(bookingInfo, expectedInfo, "Booking information doesn't match");
    }

    @Test
    public void TC15() throws InterruptedException {
        test = extent.createTest("TC15", "User can open 'Book ticket' page by clicking on 'Book ticket' link in 'Train timetable' page");
        System.out.println("TC15 - User can open 'Book ticket' page by clicking on 'Book ticket' link in 'Train timetable' page");

        HomePage homePage = new HomePage();
        homePage.open();

        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.NEW_PASSWORD);
        TimeTablePage trainTimetablePage = homePage.gotoTrainTimetablePage();
        trainTimetablePage.SelectbookTicketClick();
        Thread.sleep(200);
        Select DepartFrom= new Select(Constant.WEBDRIVER.findElement(By.xpath("//*[@id=\"content\"]/div[1]/form/fieldset/ol/li[2]/select")));
        Select ArriveStation=new Select(Constant.WEBDRIVER.findElement(By.xpath("//*[@id=\"ArriveStation\"]/select")));
        ArrayList<String> compare = new ArrayList<String>();
        compare.add(DepartFrom.getFirstSelectedOption().getText());
        compare.add(ArriveStation.getFirstSelectedOption().getText());
        List<String> expectedInfo = Arrays.asList("Sài Gòn", "Huế");
        Assert.assertEquals(compare, expectedInfo, "Booking information doesn't match");
    }

    @Test
    public void TC16()
    {
        System.out.println("TC16 -  User can cancel a ticket");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        String username =Constant.USERNAME;
        String pass=Constant.NEW_PASSWORD;
        loginPage.login(username, pass);
        BookTicketPage bookTicketPage = homePage.gotoBookTicketPage();
        LocalDate currentDate = LocalDate.now().plusDays(4);
        String departDate = currentDate.format(DateTimeFormatter.ofPattern("d"));
        bookTicketPage.selectDepartDate(departDate);
        bookTicketPage.selectDepartFrom("Sài Gòn");
        bookTicketPage.selectArriveStation("Nha Trang");
        bookTicketPage.selectSeatType("Soft bed with air conditioner");
        bookTicketPage.selectTicketAmount("1");
        bookTicketPage.clickBookTicketButton();
        String url = Constant.WEBDRIVER.getCurrentUrl();
        String[] urls = url.split("id=");
        String delete= urls[1];
        String xp ="//input[@onclick='DeleteTicket("+delete+");']";
        MyTicketPage ticket = homePage.gotoMyTicketPage();
        JavascriptExecutor js = (JavascriptExecutor) Constant.WEBDRIVER;
        js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
        ticket.clickCancelButton(xp);
        Constant.WEBDRIVER.switchTo().alert().accept();
        boolean isTicketDisplayed = true;
        try {
            WebElement CancelButtonElement = Constant.WEBDRIVER.findElement(By.xpath(xp));
            isTicketDisplayed = CancelButtonElement.isDisplayed();
        }
        catch (NoSuchElementException e) {
            isTicketDisplayed = false;
        }
        Assert.assertFalse(isTicketDisplayed, "The ticket does not disappear");
    }

    @Test
    public void TC17_ResetPassword() throws InterruptedException {
        test = extent.createTest("TC17_ResetPassword", "Reset password back to original constant password");
        System.out.println("TC17_ResetPassword - Reset password back to original constant password");
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.getTxtUsername().sendKeys(Constant.USERNAME);
        loginPage.getTxtPassword().sendKeys(Constant.NEW_PASSWORD);
        loginPage.getBtnLogin().click();
        ChangePasswordPage changePasswordPage = homePage.gotoChangePasswordPage();
        changePasswordPage.getTxtCurrentPassword().sendKeys(Constant.NEW_PASSWORD);
        changePasswordPage.getTxtNewPassword().sendKeys(Constant.PASSWORD);
        changePasswordPage.getTxtConfirmPassword().sendKeys(Constant.PASSWORD);
        changePasswordPage.getBtnChangePassword().click();
        String actualSuccessMsg = changePasswordPage.getLblChangePasswordErrorMsg().getText();
        Assert.assertTrue(actualSuccessMsg.contains("password has been updated"), "Failed to reset password");
        Thread.sleep(3000);
        System.out.println("Password reset successfully to: " + Constant.PASSWORD);
    }
}
