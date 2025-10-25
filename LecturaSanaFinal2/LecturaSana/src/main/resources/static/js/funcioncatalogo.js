 function manejarAñadirCarrito(event, form) {
        // Prevenir envío normal del formulario
        event.preventDefault();
        
        // Obtener datos del libro
        const libroId = form.querySelector('input[name="libroId"]').value;
        const titulo = form.querySelector('input[name="titulo"]').value;
        const precio = form.querySelector('input[name="precio"]').value;
        
        // Cambiar el botón
        const button = form.querySelector('button[type="submit"]');
        const textoOriginal = button.innerHTML;
        
        button.innerHTML = '<i class="bi bi-cart-check"></i> Añadido';
        button.classList.remove('btn-primary');
        button.classList.add('btn-success');
        button.disabled = true;
        
        // Mostrar mensaje de confirmación
        alert(`✅ "${titulo}" se añadió al carrito\nPrecio: S/.${parseFloat(precio).toFixed(2)}`);
        
        // Enviar formulario después de 1 segundo
        setTimeout(() => {
            form.submit();
        }, 1000);
        
        // Restaurar botón después de 2 segundos (por si hay error)
        setTimeout(() => {
            button.innerHTML = textoOriginal;
            button.classList.remove('btn-success');
            button.classList.add('btn-primary');
            button.disabled = false;
        }, 2000);
    }

    // Función para mostrar detalles (si la necesitas)
    function mostrarDetalles(libroId) {
        alert('Mostrando detalles del libro ID: ' + libroId);
    }