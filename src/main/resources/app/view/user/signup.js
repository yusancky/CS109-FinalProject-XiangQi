const signupForm = document.getElementById("signup-form");
const accountInput = document.getElementById("account");
const passwordInput = document.getElementById("password");
const confirmPasswordInput = document.getElementById("confirm-password");
const confirmPasswordCell = document.getElementById("confirm-password-cell");
const confirmPasswordWarning = document.getElementById(
  "confirm-password-warning",
);
const passwordMismatchTips = document.getElementById("password-mismatch-warning");
const signupButton = signupForm.querySelector('[type="submit"]');
const signupScreen = document.getElementById("signup-screen");
const successScreen = document.getElementById("success-screen");

function updateSignupState() {
  const passwordsMatch =
    passwordInput.value.length > 0 &&
    passwordInput.value === confirmPasswordInput.value;
  const isValid =
    accountInput.validity.valid &&
    accountInput.value.trim().length > 0 &&
    passwordsMatch;
  signupButton.disabled = !isValid;
  signupButton.classList.toggle("weui-btn_disabled", !isValid);

  const showWarning =
    confirmPasswordInput.value.length > 0 &&
    passwordInput.value !== confirmPasswordInput.value;
  confirmPasswordCell.classList.toggle("weui-cell_warn", showWarning);
  confirmPasswordWarning.hidden = !showWarning;
  passwordMismatchTips.hidden = !showWarning;
}

signupForm.addEventListener("submit", (event) => {
  event.preventDefault();
  signupScreen.hidden = true;
  successScreen.hidden = false;
  // TODO: 注册 & 登录（由 login.js 处理）
});

signupForm.addEventListener("input", updateSignupState);
updateSignupState();
