const loginForm = document.getElementById("login-form");
const accountInput = document.getElementById("account");
const passwordInput = document.getElementById("password");
const loginButton = loginForm.querySelector('[type="submit"]');
const loginScreen = document.getElementById("login-screen");
const successScreen = document.getElementById("success-screen");
const warningScreen = document.getElementById("warning-screen");

function updateLoginButton() {
  const isValid =
    accountInput.validity.valid &&
    accountInput.value.trim().length > 0 &&
    passwordInput.validity.valid;
  loginButton.disabled = !isValid;
  loginButton.classList.toggle("weui-btn_disabled", !isValid);
}

function showScreen(screen) {
  loginScreen.hidden = screen !== loginScreen;
  successScreen.hidden = screen !== successScreen;
  warningScreen.hidden = screen !== warningScreen;
}

loginForm.addEventListener("submit", (event) => {
  event.preventDefault();
  // TODO：判断密码是否正确
  if (passwordInput.value === "1234") {
    showScreen(successScreen);
    // TODO：登录
  } else {
    showScreen(warningScreen);
  }
});

loginForm.addEventListener("input", updateLoginButton);
updateLoginButton();

document.querySelectorAll("[data-retry-login]").forEach((button) => {
  button.addEventListener("click", () => {
    passwordInput.value = "";
    updateLoginButton();
    showScreen(loginScreen);
    passwordInput.focus();
  });
});
