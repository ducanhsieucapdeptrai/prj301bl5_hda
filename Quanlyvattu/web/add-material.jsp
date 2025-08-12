<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<div class="container mx-auto px-4 py-8">
    <h2 class="text-2xl font-semibold mb-6 text-purple-600">Add New Material</h2>

    <c:if test="${not empty errorMessage}">
        <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
            ${errorMessage}
        </div>
    </c:if>

    <c:if test="${not empty successMessage}">
        <div class="bg-green-100 border border-green-400 text-green-700 px-4 py-3 rounded mb-4">
            ${successMessage}
        </div>
    </c:if>

    <form action="material-add" method="post" enctype="multipart/form-data"
          class="bg-white shadow-md rounded px-8 pt-6 pb-8 mb-4">

        <!-- Material Name -->
        <div class="mb-4">
            <label for="materialName" class="block text-gray-700 font-bold mb-2">Material Name</label>
            <input type="text" id="materialName" name="materialName" required
                   class="shadow border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline" />
        </div>

        <!-- Category -->
        <div class="mb-4">
            <label for="categoryId" class="block text-gray-700 font-bold mb-2">Category</label>
            <select id="categoryId" name="categoryId" required
                    class="shadow border rounded w-full py-2 px-3 text-gray-700 focus:outline-none focus:shadow-outline">
                <option value="">Select Category</option>
                <c:forEach var="category" items="${categories}">
                    <option value="${category.categoryId}">${category.categoryName}</option>
                </c:forEach>
            </select>
        </div>

        <!-- Subcategory -->
        <div class="mb-4">
            <label for="subCategoryId" class="block text-gray-700 font-bold mb-2">Subcategory</label>
            <select id="subCategoryId" name="subCategoryId" required
                    class="shadow border rounded w-full py-2 px-3 text-gray-700 focus:outline-none focus:shadow-outline">
                <option value="">Select Subcategory</option>
            </select>
        </div>

        <!-- Unit -->
        <div class="mb-4">
            <label for="unitId" class="block text-gray-700 font-bold mb-2">Unit</label>
            <select id="unitId" name="unitId" required
                    class="shadow border rounded w-full py-2 px-3 text-gray-700 focus:outline-none focus:shadow-outline">
                <option value="">Select Unit</option>
                <c:forEach var="unit" items="${units}">
                    <option value="${unit.unitId}">${unit.name}</option>
                </c:forEach>
            </select>
        </div>

        <!-- Status -->
        <div class="mb-4">
            <label for="statusId" class="block text-gray-700 font-bold mb-2">Status</label>
            <select id="statusId" name="statusId" required
                    class="shadow border rounded w-full py-2 px-3 text-gray-700 focus:outline-none focus:shadow-outline">
                <option value="">Select Status</option>
                <c:forEach var="status" items="${statuses}">
                    <option value="${status.statusId}">${status.statusName}</option>
                </c:forEach>
            </select>
        </div>

        <!-- Image -->
        <div class="mb-4">
            <label for="image" class="block text-gray-700 font-bold mb-2">Image</label>
            <input type="file" id="image" name="image" accept="image/*"
                   class="shadow border rounded w-full py-2 px-3 text-gray-700 focus:outline-none focus:shadow-outline" />
        </div>

        <!-- Description -->
        <div class="mb-4">
            <label for="description" class="block text-gray-700 font-bold mb-2">Description</label>
            <textarea id="description" name="description" rows="4"
                      class="shadow border rounded w-full py-2 px-3 text-gray-700 focus:outline-none focus:shadow-outline"></textarea>
        </div>

        <!-- Submit -->
        <div class="flex items-center justify-between">
            <button type="submit"
                    class="bg-purple-600 hover:bg-purple-700 text-white font-bold py-2 px-4 rounded focus:outline-none focus:shadow-outline">
                Add Material
            </button>
            <a href="${pageContext.request.contextPath}/materiallist"
               class="inline-block align-baseline font-bold text-sm text-gray-600 hover:text-black">
                Cancel
            </a>
        </div>
    </form>
</div>

<!-- Load subcategories dynamically -->
<script>
    document.addEventListener('DOMContentLoaded', function () {
        const subcategories = <c:out value="${subcategoriesJson}" escapeXml="false" />;
        const categorySelect = document.getElementById('categoryId');
        const subcategorySelect = document.getElementById('subCategoryId');

        function updateSubcategories() {
            const selectedCategoryId = categorySelect.value;
            subcategorySelect.innerHTML = '<option value="">Select Subcategory</option>';

            const filtered = subcategories.filter(sub => sub.categoryId == selectedCategoryId);
            filtered.forEach(sub => {
                const option = document.createElement('option');
                option.value = sub.id;
                option.textContent = sub.name;
                subcategorySelect.appendChild(option);
            });
        }

        categorySelect.addEventListener('change', updateSubcategories);
    });
</script>
