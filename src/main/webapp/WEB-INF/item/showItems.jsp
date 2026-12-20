
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="items.model.Item" %>
<%@ page import="java.util.List" %>

<%
    List<Item> items = (List<Item>) request.getAttribute("items");

    String userName = (String) session.getAttribute("userName");

    if (userName == null || userName.trim().isEmpty()) {
        userName = "My Account";
    }

    String avatarLetter = userName.substring(0, 1).toUpperCase();
%>

<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Items Management</title>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: 'Segoe UI', sans-serif;
}

body {
    background: #f4f6fb;
    color: #202b46;
}

/* ================= NAVBAR ================= */

.navbar {
    width: 100%;
    min-height: 85px;
    background: #17243a;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px 6%;
    box-shadow: 0 4px 18px rgba(0,0,0,0.12);
}

.logo {
    color: white;
    font-size: 23px;
    font-weight: 700;
    letter-spacing: 0.5px;
}

.nav-right {
    display: flex;
    align-items: center;
    gap: 25px;
}

/* ================= USER PROFILE ================= */

.profile-menu {
    position: relative;
}

.profile-trigger {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 8px 14px;
    border-radius: 30px;
    cursor: pointer;
    transition: 0.3s;
}

.profile-trigger:hover {
    background: rgba(255,255,255,0.08);
}

.avatar {
    width: 43px;
    height: 43px;
    border-radius: 50%;
    background: linear-gradient(135deg, #4169e1, #75a5ff);
    border: 2px solid #55baff;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 19px;
    font-weight: 700;
}

.user-name {
    color: white;
    font-size: 15px;
    font-weight: 600;
}

.arrow {
    color: #d5deed;
    font-size: 13px;
    transition: 0.3s;
}

.profile-menu:hover .arrow {
    transform: rotate(180deg);
}

/* ================= DROPDOWN ================= */

.dropdown {
    position: absolute;
    top: calc(100% + 12px);
    right: 0;
    width: 225px;
    background: #1c2a40;
    border: 1px solid #34445e;
    border-radius: 12px;
    padding: 10px;
    box-shadow: 0 12px 30px rgba(0,0,0,0.25);
    opacity: 0;
    visibility: hidden;
    transform: translateY(10px);
    transition: 0.25s;
    z-index: 1000;
}

.profile-menu:hover .dropdown,
.profile-menu:focus-within .dropdown {
    opacity: 1;
    visibility: visible;
    transform: translateY(0);
}

.dropdown a {
    display: flex;
    align-items: center;
    gap: 13px;
    color: #e8edf6;
    text-decoration: none;
    padding: 12px;
    font-size: 14px;
    border-radius: 7px;
    transition: 0.2s;
}

.dropdown a:hover {
    background: #30415d;
    color: white;
}

.dropdown-icon {
    width: 20px;
    text-align: center;
    font-size: 16px;
}

.dropdown-divider {
    height: 1px;
    background: #3a4960;
    margin: 7px 3px;
}

/* Delete Account POST button */

.dropdown form {
    margin: 0;
}

.dropdown form button.delete-link {
    display: flex;
    align-items: center;
    gap: 13px;
    width: 100%;
    padding: 12px;
    border: none;
    border-radius: 7px;
    background: transparent;
    color: #e8edf6;
    text-align: left;
    font-family: inherit;
    font-size: 14px;
    cursor: pointer;
    transition: 0.2s;
}

.dropdown form button.delete-link:hover {
    background: #512c37;
    color: #ff8585;
}

.dropdown .logout-link {
    font-weight: 600;
}

/* ================= MAIN CONTENT ================= */

.container {
    max-width: 1200px;
    margin: 40px auto;
    padding: 0 6%;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
}

.header h1 {
    font-size: 28px;
}

.header p {
    color: #888;
    margin-top: 6px;
}

/* ================= TABLE ================= */

.table-container {
    background: white;
    border-radius: 14px;
    padding: 25px;
    box-shadow: 0 5px 25px rgba(0,0,0,0.04);
    overflow-x: auto;
}

table {
    width: 100%;
    border-collapse: collapse;
    text-align: left;
}

thead {
    background: #f7f8fc;
}

th {
    color: #777;
    font-size: 13px;
    font-weight: 600;
    padding: 17px 15px;
}

td {
    padding: 18px 15px;
    border-bottom: 1px solid #eee;
    font-size: 14px;
}

tbody tr:hover {
    background: #fafbff;
}

.item-name {
    font-weight: 600;
    color: #202b46;
}

.item-id {
    color: #888;
}

.price {
    color: #4169e1;
    font-weight: 700;
}

.status {
    display: inline-block;
    padding: 6px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
}

.available {
    background: #e6f7ef;
    color: #15945b;
}

.out-stock {
    background: #ffe9e9;
    color: #d64545;
}

.actions {
    display: flex;
    gap: 8px;
}

.btn {
    border: none;
    padding: 8px 13px;
    border-radius: 7px;
    cursor: pointer;
    font-size: 12px;
    font-weight: 600;
    text-decoration: none;
}

.edit-btn {
    background: #edf2ff;
    color: #4169e1;
}

.delete-btn {
    background: #ffecec;
    color: #d64545;
}

.add-btn {
    background: #4169e1;
    color: white;
    padding: 12px 20px;
    border-radius: 9px;
    text-decoration: none;
    font-weight: 600;
    display: inline-block;
    border: none;
}

.add-btn:hover {
    background: #3154c5;
}

/* ================= EMPTY STATE ================= */

.empty-state {
    background: white;
    border-radius: 14px;
    padding: 65px 25px;
    text-align: center;
    box-shadow: 0 5px 25px rgba(0,0,0,0.04);
}

.empty-icon {
    font-size: 55px;
    margin-bottom: 20px;
}

.empty-state h2 {
    color: #202b46;
    font-size: 23px;
    margin-bottom: 12px;
}

.empty-state p {
    color: #888;
    font-size: 14px;
    margin-bottom: 25px;
    line-height: 1.7;
}

/* ================= FOOTER ================= */

.footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 25px;
    padding: 15px 5px;
    color: #888;
    font-size: 13px;
}

/* ================= RESPONSIVE ================= */

@media(max-width: 700px) {
    .navbar {
        padding: 15px 4%;
    }

    .logo {
        font-size: 19px;
    }

    .user-name {
        display: none;
    }

    .container {
        padding: 0 12px;
        margin-top: 25px;
    }

    .header {
        align-items: flex-start;
        gap: 15px;
        flex-direction: column;
    }

    .footer {
        flex-direction: column;
        gap: 15px;
    }

    .table-container {
        padding: 12px;
    }
}
</style>
</head>

<body>

<!-- ================= NAVBAR ================= -->

<nav class="navbar">

    <div class="logo">
        E-Commerce
    </div>

    <div class="nav-right">

        <div class="profile-menu">

            <div class="profile-trigger" tabindex="0">

                <div class="avatar">
                    <%= avatarLetter %>
                </div>

                <span class="user-name">
                    <%= userName %>
                </span>

                <span class="arrow">▼</span>

            </div>

            <div class="dropdown">

                <a href="${pageContext.request.contextPath}/account">
                    <span class="dropdown-icon">👤</span>
                    My Account
                </a>

                <a href="${pageContext.request.contextPath}/changePassword">
                    <span class="dropdown-icon">🔒</span>
                    Change Password
                </a>

                <div class="dropdown-divider"></div>

                <!-- Delete Account: POST request -->
                <form method="post"
                      action="${pageContext.request.contextPath}/deleteAccount"
                      onsubmit="return confirm('Are you sure you want to delete your account?')">

                    <button type="submit" class="delete-link">
                        <span class="dropdown-icon">🗑</span>
                        Delete Account
                    </button>

                </form>

                <div class="dropdown-divider"></div>

                <a class="logout-link"
                   href="${pageContext.request.contextPath}/logout">

                    <span class="dropdown-icon">↪</span>
                    Logout

                </a>

            </div>

        </div>

    </div>

</nav>

<!-- ================= MAIN CONTENT ================= -->

<div class="container">

    <div class="header">

        <div>
            <h1>Items Management</h1>
            <p>Manage your store products and inventory</p>
        </div>

    </div>

    <% if (items != null && !items.isEmpty()) { %>

        <div class="table-container">

            <table>

                <thead>
                    <tr>
                        <th>ITEM ID</th>
                        <th>ITEM NAME</th>
                        <th>PRICE</th>
                        <th>QUANTITY</th>
                        <th>STATUS</th>
                        <th>ACTIONS</th>
                    </tr>
                </thead>

                <tbody>

                <% for (Item item : items) { %>

                    <tr>

                        <td class="item-id">
                            #<%= item.getId() %>
                        </td>

                        <td class="item-name">
                            <%= item.getName() %>
                        </td>

                        <td class="price">
                            $<%= item.getPrice() %>
                        </td>

                        <td>
                            <%= item.getTotalNumber() %>
                        </td>

                        <td>

                            <span class="status <%= item.getTotalNumber() > 0 ? "available" : "out-stock" %>">
                                <%= item.getTotalNumber() > 0 ? "Available" : "Out of Stock" %>
                            </span>

                        </td>

                        <td>

                            <div class="actions">

                                <a class="btn edit-btn"
                                   href="${pageContext.request.contextPath}/ItemController/showItem?itemId=<%= item.getId() %>">
                                    Edit
                                </a>

                                <form action="${pageContext.request.contextPath}/ItemController/deleteItem"
                                      method="post"
                                      onsubmit="return confirm('Are you sure?')">

                                    <input type="hidden"
                                           name="itemId"
                                           value="<%= item.getId() %>">

                                    <button type="submit" class="btn delete-btn">
                                        Delete
                                    </button>

                                </form>

                            </div>

                        </td>

                    </tr>

                <% } %>

                </tbody>

            </table>

        </div>

    <% } else { %>

        <div class="empty-state">

            <div class="empty-icon">📦</div>

            <h2>No Items Available</h2>

            <p>
                Your inventory is currently empty.<br>
                Start adding products to manage your store.
            </p>

            <a href="${pageContext.request.contextPath}/ItemController/addItem"
               class="add-btn">
                + Add Your First Item
            </a>

        </div>

    <% } %>

    <!-- ================= FOOTER ================= -->

    <div class="footer">

        <span>
            Total Items: <%= items != null ? items.size() : 0 %>
        </span>

        <a href="${pageContext.request.contextPath}/ItemController/addItem"
           class="add-btn">
            + Add New Item
        </a>

    </div>

</div>

</body>
</html>
