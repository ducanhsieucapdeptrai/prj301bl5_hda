<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

<div class="max-w-5xl mx-auto bg-white rounded-lg shadow p-6">
    <h2 class="text-2xl font-bold text-yellow-800 mb-6">Create Repair Order</h2>

    <c:if test="${not empty error}">
        <c:if test="${not empty debugLogs}">
            <div class="bg-gray-100 text-sm text-gray-800 border border-gray-300 rounded p-3 mb-4">
                <strong>Debug Logs:</strong><br/>
                <c:out value="${debugLogs}" escapeXml="false" />
            </div>
        </c:if>

        <div class="bg-red-100 text-red-700 border border-red-300 rounded p-3 mb-4">
            ${error}
        </div>
    </c:if>


    <p class="text-sm text-gray-700 mb-4">
        <strong>Sender:</strong> ${senderName}
    </p>

    <form id="submitForm" action="create-repair-order" method="post">
        <input type="hidden" name="requestId" value="${requestId}" />
        <input type="hidden" name="submitFlag" value="true" />

        <div class="overflow-x-auto mt-6">
            <table class="min-w-full bg-white border rounded text-sm">
                <thead class="bg-gray-100 text-gray-700">
                    <tr>
                        <th class="p-2 border text-center">No</th>
                        <th class="p-2 border text-left">Material</th>
                        <th class="p-2 border text-right">Quantity</th>
                        <th class="p-2 border text-left">Unit</th>
                        <th class="p-2 border text-right">Estimated Price / Unit (VND)</th>
                        <th class="p-2 border text-right">Total (VND)</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="m" items="${detailList}" varStatus="loop">
                        <tr class="hover:bg-gray-50">
                            <td class="p-2 border text-center">${loop.index + 1}</td>
                            <td class="p-2 border">${m.materialName}</td>
                            <td class="p-2 border text-right" id="qty_${m.materialId}">
                                ${m.quantity} <span>(${m.unitName})</span>
                                <input type="hidden" name="materialId_${loop.index}" value="${m.materialId}" />
                                <input type="hidden" name="quantity_${loop.index}" value="${m.quantity}" />
                            </td>
                            <td class="p-2 border text-left">${m.unitName}</td>
                            <td class="p-2 border">
                                <div class="flex justify-end">
                                    <div class="relative w-1/2">
                                        <input type="number"
                                               name="unitPrice_${m.materialId}"
                                               id="unitPrice_${m.materialId}"
                                               step="1000"
                                               min="0"
                                               required
                                               placeholder="0"
                                               class="w-full pl-2 pr-10 py-1.5 rounded-md border border-gray-300 shadow-sm text-sm text-right focus:ring-2 focus:ring-blue-500 focus:outline-none estimated-price-display"
                                               oninput="updateTotal(${m.materialId}, ${m.quantity})" />
                                        <span class="absolute right-2 top-1/2 transform -translate-y-1/2 text-gray-500 text-xs font-medium">VND</span>
                                    </div>
                                </div>
                            </td>
                            <td class="p-2 border text-right text-green-700 font-semibold total-cell" id="total_${m.materialId}">0</td>
                        </tr>
                    </c:forEach>
                </tbody>
                <tfoot>
                    <tr class="bg-gray-100 font-bold">
                        <td colspan="5" class="p-2 border text-right">Grand Total (VND)</td>
                        <td class="p-2 border text-right text-green-800" id="grandTotal">0</td>
                    </tr>
                </tfoot>
            </table>
        </div>

        <div class="flex items-start gap-2 text-sm text-gray-700 my-4">
            <input type="checkbox" id="confirmCheckbox" class="h-4 w-4 mt-1 text-green-600" />
            <label for="confirmCheckbox">I confirm the accuracy and responsibility of this Repair Order.</label>
        </div>

        <div class="flex justify-end gap-4">
            <button type="button" onclick="confirmSubmit()"
                    class="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded-lg shadow">
                Submit Repair Order
            </button>
            <button type="button" onclick="history.back()"
                    class="bg-gray-500 hover:bg-gray-600 text-white px-6 py-2 rounded-lg shadow">
                Cancel
            </button>
        </div>
    </form>

</div>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        function formatCurrencyVN(num) {
            if (isNaN(num)) return "0";
            return num.toLocaleString('vi-VN');
        }

        function parseCurrencyVN(str) {
            if (!str) return 0;
            return parseFloat(str.replace(/\./g, '').replace(/[^\d]/g, '')) || 0;
        }

        function updateLineTotal(index, shouldFormat = false) {
            const priceInput = document.querySelector(`.estimated-price-display[data-index="${index}"]`);
            const hiddenPrice = document.getElementById(`estimatedPrice_${index}`);
            const quantityInput = document.querySelector(`.quantity-input[data-index="${index}"]`);
            const totalCell = document.querySelector(`.total-cell[data-index="${index}"]`);

            if (!priceInput || !hiddenPrice || !quantityInput || !totalCell) {
                return;
            }

            let price = parseCurrencyVN(priceInput.value);
            let quantity = parseFloat(quantityInput.value) || 0;
            let total = price * quantity;

            if (shouldFormat) {
                priceInput.value = price > 0 ? formatCurrencyVN(price) : "";
            }
            hiddenPrice.value = price;
            totalCell.innerText = formatCurrencyVN(total);

            updateGrandTotal();
        }

        function updateGrandTotal() {
            let grand = 0;
            document.querySelectorAll('.total-cell').forEach(cell => {
                let val = parseCurrencyVN(cell.textContent);
                grand += val;
            });

            const grandTotalCell = document.getElementById('grand-total-cell');
            if (grandTotalCell)
                grandTotalCell.innerText = formatCurrencyVN(grand);
        }

        // Gắn sự kiện input cho cả giá và số lượng
        const priceInputs = document.querySelectorAll('.estimated-price-display');
        priceInputs.forEach((input, idx) => {
            input.addEventListener('input', () => updateLineTotal(idx, false));
            input.addEventListener('blur', () => updateLineTotal(idx, true));
            updateLineTotal(idx, true);
        });
        const quantityInputs = document.querySelectorAll('.quantity-input');
        quantityInputs.forEach((input, idx) => {
            input.addEventListener('input', () => updateLineTotal(idx, false));
            input.addEventListener('blur', () => updateLineTotal(idx, true));
        });
    });

    function updateTotal(materialId, quantity) {
        const unitPriceInput = document.getElementById('unitPrice_' + materialId);
        const totalCell = document.getElementById('total_' + materialId);
        const unitPrice = parseFloat(unitPriceInput.value) || 0;
        const total = unitPrice * quantity;
        totalCell.textContent = total.toLocaleString('en-US');
        updateGrandTotal();
    }
    function updateGrandTotal() {
        let grandTotal = 0;
        document.querySelectorAll('[id^="total_"]').forEach(cell => {
            const val = parseFloat(cell.textContent.replace(/,/g, '')) || 0;
            grandTotal += val;
        });
        document.getElementById('grandTotal').textContent = grandTotal.toLocaleString('en-US');
    }

    function confirmSubmit() {
        const checkbox = document.getElementById('confirmCheckbox');
        if (!checkbox.checked) {
            Swal.fire({
                icon: 'warning',
                title: 'Confirmation Required',
                text: 'You must confirm responsibility before submitting the repair order.',
                confirmButtonText: 'OK'
            });
            return;
        }
        Swal.fire({
            title: 'Confirm Submit',
            text: 'Are you sure you want to submit this Repair Order?',
            icon: 'question',
            showCancelButton: true,
            confirmButtonColor: '#d97706',
            cancelButtonColor: '#6b7280',
            confirmButtonText: 'Yes, Submit'
        }).then((result) => {
            if (result.isConfirmed) {
                document.getElementById('submitForm').submit();
            }
        });
    }
</script>
