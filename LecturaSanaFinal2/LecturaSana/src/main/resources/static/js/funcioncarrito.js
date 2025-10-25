// =============================
// Función para renderizar el carrito
// =============================
function renderCart() {
    const cartItemsContainer = document.getElementById("cart-items");
    const cartTotal = document.getElementById("cart-total");
    const cartCount = document.getElementById("cart-count");

    let cart = JSON.parse(localStorage.getItem("cart")) || [];

    if (!cartItemsContainer) return; // Evita errores si no estamos en la página carrito

    if (cart.length === 0) {
        cartItemsContainer.innerHTML = `<tr><td colspan="5" class="text-center">Tu carrito está vacío</td></tr>`;
        if (cartTotal) cartTotal.textContent = "S/.0.00";
        if (cartCount) cartCount.textContent = "0";
        return;
    }

    let total = 0;
    cartItemsContainer.innerHTML = "";
    cart.forEach((item, index) => {
        const subtotal = item.price * item.quantity;
        total += subtotal;

        cartItemsContainer.innerHTML += `
            <tr>
                <td>${item.title}</td>
                <td>S/.${item.price.toFixed(2)}</td>
                <td>
                    <input type="number" class="form-control form-control-sm w-50 quantity-input" 
                        value="${item.quantity}" min="1" data-index="${index}">
                </td>
                <td>S/.${subtotal.toFixed(2)}</td>
                <td>
                    <button class="btn btn-sm btn-danger remove-item" data-index="${index}">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            </tr>
        `;
    });

    if (cartTotal) cartTotal.textContent = `S/.${total.toFixed(2)}`;
    if (cartCount) cartCount.textContent = cart.reduce((sum, item) => sum + item.quantity, 0);

    // Listeners para cambios de cantidad
    document.querySelectorAll(".quantity-input").forEach(input => {
        input.addEventListener("change", function () {
            let cart = JSON.parse(localStorage.getItem("cart")) || [];
            const index = this.getAttribute("data-index");
            cart[index].quantity = parseInt(this.value) || 1;
            localStorage.setItem("cart", JSON.stringify(cart));
            renderCart();
        });
    });

    // Listeners para eliminar
    document.querySelectorAll(".remove-item").forEach(button => {
        button.addEventListener("click", function () {
            let cart = JSON.parse(localStorage.getItem("cart")) || [];
            const index = this.getAttribute("data-index");
            cart.splice(index, 1);
            localStorage.setItem("cart", JSON.stringify(cart));
            renderCart();
        });
    });
}

// =============================
// Inicialización en carrito
// =============================
document.addEventListener('DOMContentLoaded', function () {
    // Renderizar carrito si estamos en la página del carrito
    if (document.getElementById("cart-items")) {
        renderCart();
    }

    // Vaciar carrito
    const clearCartBtn = document.getElementById("clear-cart");
    if (clearCartBtn) {
        clearCartBtn.addEventListener("click", () => {
            localStorage.removeItem("cart");
            renderCart();
        });
    }
});
