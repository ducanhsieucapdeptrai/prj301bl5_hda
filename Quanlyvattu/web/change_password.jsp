<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>





<div class="mb-6 flex justify-between items-start">
    <div>
        <h1 class="text-2xl font-bold text-gray-900 flex items-center">
            <i class="fas fa-key mr-3 text-blue-600"></i>
            Change Password
        </h1>
        <p class="text-gray-600 mt-1">Update your password to keep your account secure</p>
    </div>
    <div class="flex space-x-2">
        <a href="${pageContext.request.contextPath}/dashboard" 
           class="bg-gray-500 text-white px-4 py-2 rounded-md hover:bg-gray-600 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition duration-200 flex items-center">
            <i class="fas fa-arrow-left mr-2"></i>Back
        </a>
    </div>
</div>


<div class="max-w-md mx-auto">
    <div class="bg-white rounded-lg shadow-md p-6">
        
        <c:if test="${not empty error}">
            <div class="mb-4 p-4 bg-red-50 border border-red-200 rounded-lg">
                <div class="flex items-center">
                    <i class="fas fa-exclamation-circle text-red-500 mr-2"></i>
                    <span class="text-red-700">${error}</span>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty message}">
            <div class="mb-4 p-4 bg-green-50 border border-green-200 rounded-lg">
                <div class="flex items-center">
                    <i class="fas fa-check-circle text-green-500 mr-2"></i>
                    <span class="text-green-700">${message}</span>
                </div>
            </div>
        </c:if>

        <form method="post" action="change-password" id="changePasswordForm">
            
            <div class="mb-4">
                <label class="block text-sm font-medium text-gray-700 mb-2">
                    <i class="fas fa-envelope mr-2 text-gray-500"></i>Email
                </label>
                <input type="email" 
                       class="w-full px-3 py-2 border border-gray-300 rounded-md bg-gray-50 text-gray-600" 
                       name="email" 
                       value="${sessionScope.currentUser.email}" 
                       readonly>
            </div>

            
            <div class="mb-4">
                <label for="currentPassword" class="block text-sm font-medium text-gray-700 mb-2">
                    <i class="fas fa-lock mr-2 text-gray-500"></i>Current Password
                </label>
                <div class="relative">
                    <input type="password" id="currentPassword" name="currentPassword" required
                           class="w-full px-3 py-2 pr-10 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                           placeholder="Enter your current password">
                    <button type="button" onclick="togglePassword('currentPassword')" 
                            class="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-gray-600">
                        <i class="fas fa-eye" id="currentPassword-icon"></i>
                    </button>
                </div>
            </div>

            
            <div class="mb-4">
                <label for="newPassword" class="block text-sm font-medium text-gray-700 mb-2">
                    <i class="fas fa-key mr-2 text-gray-500"></i>New Password
                </label>
                <div class="relative">
                    <input type="password" id="newPassword" name="newPassword" required
                           class="w-full px-3 py-2 pr-10 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                           placeholder="Enter new password (at least 6 characters)">
                    <button type="button" onclick="togglePassword('newPassword')" 
                            class="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-gray-600">
                        <i class="fas fa-eye" id="newPassword-icon"></i>
                    </button>
                </div>
            </div>

           
            <div class="mb-4">
                <label for="confirmPassword" class="block text-sm font-medium text-gray-700 mb-2">
                    <i class="fas fa-shield-alt mr-2 text-gray-500"></i>Confirm New Password
                </label>
                <div class="relative">
                    <input type="password" id="confirmPassword" name="confirmPassword" required
                           class="w-full px-3 py-2 pr-10 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                           placeholder="Re-enter new password">
                    <button type="button" onclick="togglePassword('confirmPassword')" 
                            class="absolute inset-y-0 right-0 pr-3 flex items-center text-gray-400 hover:text-gray-600">
                        <i class="fas fa-eye" id="confirmPassword-icon"></i>
                    </button>
                </div>
                <div id="passwordMatch" class="mt-1 text-sm"></div>
            </div>

           
            <div class="flex space-x-3">
                <button type="submit" 
                        class="flex-1 bg-blue-600 text-white py-2 px-4 rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition duration-200">
                    <i class="fas fa-save mr-2"></i>Change Password
                </button>
                <button type="button" 
                        onclick="resetForm()" 
                        class="flex-1 bg-orange-500 text-white py-2 px-4 rounded-md hover:bg-orange-600 focus:outline-none focus:ring-2 focus:ring-orange-500 focus:ring-offset-2 transition duration-200">
                    <i class="fas fa-redo mr-2"></i>Reset
                </button>
            </div>
        </form>
    </div>
</div>


<script>
   
    function checkPasswordMatch() {
        const newPassword = document.getElementById('newPassword').value;
        const confirmPassword = document.getElementById('confirmPassword').value;
        const matchDiv = document.getElementById('passwordMatch');
        
        if (confirmPassword.length > 0) {
            if (newPassword === confirmPassword) {
                matchDiv.innerHTML = '<small class="text-green-600"><i class="fas fa-check mr-1"></i>Passwords match</small>';
            } else {
                matchDiv.innerHTML = '<small class="text-red-600"><i class="fas fa-times mr-1"></i>Passwords do not match</small>';
            }
        } else {
            matchDiv.innerHTML = '';
        }
    }

    document.getElementById('newPassword').addEventListener('input', checkPasswordMatch);
    document.getElementById('confirmPassword').addEventListener('input', checkPasswordMatch);

    
    function resetForm() {
        if (confirm('Are you sure you want to reset the form? All entered information will be lost.')) {
            document.getElementById('currentPassword').value = '';
            document.getElementById('newPassword').value = '';
            document.getElementById('confirmPassword').value = '';
            document.getElementById('passwordMatch').innerHTML = '';

            document.getElementById('currentPassword').type = 'password';
            document.getElementById('newPassword').type = 'password';
            document.getElementById('confirmPassword').type = 'password';

            document.getElementById('currentPassword-icon').className = 'fas fa-eye';
            document.getElementById('newPassword-icon').className = 'fas fa-eye';
            document.getElementById('confirmPassword-icon').className = 'fas fa-eye';

            document.getElementById('currentPassword').focus();
        }
    }

   
    function togglePassword(fieldId) {
        const field = document.getElementById(fieldId);
        const icon = document.getElementById(fieldId + '-icon');

        if (field.type === 'password') {
            field.type = 'text';
            icon.className = 'fas fa-eye-slash';
        } else {
            field.type = 'password';
            icon.className = 'fas fa-eye';
        }
    }

   
    document.getElementById('changePasswordForm').addEventListener('submit', function(e) {
        const newPassword = document.getElementById('newPassword').value;
        const confirmPassword = document.getElementById('confirmPassword').value;

        if (newPassword !== confirmPassword) {
            e.preventDefault();
            alert('New password and confirmation do not match!');
            return false;
        }

        if (newPassword.length < 6) {
            e.preventDefault();
            alert('New password must be at least 6 characters long!');
            return false;
        }
    });
</script>
