<!DOCTYPE html>
<html>
<head>
	<#-- import macro -->
	<#import "../common/common.macro.ftl" as netCommon>

	<!-- 1-style start -->
	<@netCommon.commonStyle />
	<link rel="stylesheet" href="${request.contextPath}/static/plugins/bootstrap-table/bootstrap-table.min.css">
	<link rel="stylesheet" href="${request.contextPath}/static/adminlte/plugins/iCheck/square/blue.css">
	<!-- 1-style end -->

</head>
<body class="hold-transition" style="background-color: #ecf0f5;">
<div class="wrapper">
	<section class="content">

		<!-- 2-content start -->

		<#-- 查询区域 -->
		<div class="box" style="margin-bottom:9px;">
			<div class="box-body">
				<div class="row" id="data_filter" >
					<div class="col-xs-3">
						<div class="input-group">
							<span class="input-group-addon">状态</span>
							<select class="form-control" id="status" >
								<option value="-1" >${I18n.system_all}</option>
								<option value="1" >${I18n.system_normal}</option>
								<option value="0" >${I18n.system_disable}</option>
							</select>
						</div>
					</div>
					<div class="col-xs-3">
						<div class="input-group">
							<span class="input-group-addon">租户编码</span>
							<input type="text" class="form-control" id="tenantCode" autocomplete="on" >
						</div>
					</div>
					<div class="col-xs-3">
						<div class="input-group">
							<span class="input-group-addon">租户名称</span>
							<input type="text" class="form-control" id="tenantName" autocomplete="on" >
						</div>
					</div>

					<div class="col-xs-1">
						<button class="btn btn-block btn-primary searchBtn" >${I18n.system_search}</button>
					</div>
					<div class="col-xs-1">
						<button class="btn btn-block btn-default resetBtn" >${I18n.system_reset}</button>
					</div>
				</div>
			</div>
		</div>

		<#-- 数据表格区域 -->
		<div class="row">
			<div class="col-xs-12">
				<div class="box">
					<div class="box-header pull-left" id="data_operation" >
						<button class="btn btn-sm btn-info add" type="button"><i class="fa fa-plus" ></i>${I18n.system_opt_add}</button>
						<button class="btn btn-sm btn-warning selectOnlyOne update" type="button"><i class="fa fa-edit"></i>${I18n.system_opt_edit}</button>
						<button class="btn btn-sm btn-danger selectAny delete" type="button"><i class="fa fa-remove "></i>${I18n.system_opt_del}</button>
					</div>
					<div class="box-body" >
						<table id="data_list" class="table table-bordered table-striped" width="100%" >
							<thead></thead>
							<tbody></tbody>
							<tfoot></tfoot>
						</table>
					</div>
				</div>
			</div>
		</div>

		<!-- 新增.模态框 -->
		<div class="modal fade" id="addModal" tabindex="-1" role="dialog"  aria-hidden="true">
			<div class="modal-dialog">
				<div class="modal-content">
					<div class="modal-header">
						<h4 class="modal-title" >新增租户</h4>
					</div>
					<div class="modal-body">
						<form class="form-horizontal form" role="form" >
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">租户编码<font color="red">*</font></label>
								<div class="col-sm-8"><input type="text" class="form-control" name="tenantCode" placeholder="请输入租户编码" maxlength="64" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">租户名称<font color="red">*</font></label>
								<div class="col-sm-8"><input type="text" class="form-control" name="tenantName" placeholder="请输入租户名称" maxlength="128" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">描述</label>
								<div class="col-sm-8"><input type="text" class="form-control" name="description" placeholder="请输入描述" maxlength="256" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">状态</label>
								<div class="col-sm-8">
									<select class="form-control" name="status">
										<option value="1" >${I18n.system_normal}</option>
										<option value="0" >${I18n.system_disable}</option>
									</select>
								</div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">联系人</label>
								<div class="col-sm-8"><input type="text" class="form-control" name="contactName" placeholder="请输入联系人" maxlength="64" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">联系电话</label>
								<div class="col-sm-8"><input type="text" class="form-control" name="contactPhone" placeholder="请输入联系电话" maxlength="32" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">联系邮箱</label>
								<div class="col-sm-8"><input type="text" class="form-control" name="contactEmail" placeholder="请输入联系邮箱" maxlength="128" ></div>
							</div>

							<hr>
							<div class="form-group">
								<div class="col-sm-offset-3 col-sm-6">
									<button type="submit" class="btn btn-primary"  >${I18n.system_save}</button>
									<button type="button" class="btn btn-default" data-dismiss="modal">${I18n.system_cancel}</button>
								</div>
							</div>

						</form>
					</div>
				</div>
			</div>
		</div>

		<!-- 更新.模态框 -->
		<div class="modal fade" id="updateModal" tabindex="-1" role="dialog"  aria-hidden="true">
			<div class="modal-dialog">
				<div class="modal-content">
					<div class="modal-header">
						<h4 class="modal-title" >编辑租户</h4>
					</div>
					<div class="modal-body">
						<form class="form-horizontal form" role="form" >
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">租户编码<font color="red">*</font></label>
								<div class="col-sm-8"><input type="text" class="form-control" name="tenantCode" placeholder="请输入租户编码" maxlength="64" readonly ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">租户名称<font color="red">*</font></label>
								<div class="col-sm-8"><input type="text" class="form-control" name="tenantName" placeholder="请输入租户名称" maxlength="128" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">描述</label>
								<div class="col-sm-8"><input type="text" class="form-control" name="description" placeholder="请输入描述" maxlength="256" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">状态</label>
								<div class="col-sm-8">
									<select class="form-control" name="status">
										<option value="1" >${I18n.system_normal}</option>
										<option value="0" >${I18n.system_disable}</option>
									</select>
								</div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">联系人</label>
								<div class="col-sm-8"><input type="text" class="form-control" name="contactName" placeholder="请输入联系人" maxlength="64" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">联系电话</label>
								<div class="col-sm-8"><input type="text" class="form-control" name="contactPhone" placeholder="请输入联系电话" maxlength="32" ></div>
							</div>
							<div class="form-group">
								<label for="lastname" class="col-sm-2 control-label">联系邮箱</label>
								<div class="col-sm-8"><input type="text" class="form-control" name="contactEmail" placeholder="请输入联系邮箱" maxlength="128" ></div>
							</div>

							<hr>
							<div class="form-group">
								<div class="col-sm-offset-3 col-sm-6">
									<button type="submit" class="btn btn-primary"  >${I18n.system_save}</button>
									<button type="button" class="btn btn-default" data-dismiss="modal">${I18n.system_cancel}</button>
									<input type="hidden" name="id" >
								</div>
							</div>

						</form>
					</div>
				</div>
			</div>
		</div>

		<!-- 2-content end -->

	</section>
</div>

<!-- 3-script start -->
<@netCommon.commonScript />
<script src="${request.contextPath}/static/plugins/bootstrap-table/bootstrap-table.min.js"></script>
<script src="${request.contextPath}/static/plugins/bootstrap-table/locale/<#if I18n.admin_i18n?? && I18n.admin_i18n == 'en'>bootstrap-table-en-US.min.js<#else>bootstrap-table-zh-CN.min.js</#if>"></script>
<script src="${request.contextPath}/static/adminlte/plugins/iCheck/icheck.min.js"></script>
<#-- admin table -->
<script src="${request.contextPath}/static/biz/common/admin.table.js"></script>
<script>
	$(function() {

		/**
		 * init table
		 */
		$.adminTable.initTable({
			table: '#data_list',
			url: base_url + "/tenant/pageList",
			queryParams: function (params) {
				var obj = {};
				obj.tenantCode = $('#tenantCode').val();
				obj.tenantName = $('#tenantName').val();
				obj.status = $('#status').val();
				obj.offset = params.offset;
				obj.pagesize = params.limit;
				return obj;
			},
			columns:[
				{
					checkbox: true,
					field: 'state',
					width: '5',
					widthUnit: '%',
					align: 'center',
					valign: 'middle'
				},{
					title: '租户编码',
					field: 'tenantCode',
					width: '20',
					widthUnit: '%',
					align: 'left'
				},{
					title: '租户名称',
					field: 'tenantName',
					width: '25',
					widthUnit: '%',
					align: 'left'
				},{
					title: '描述',
					field: 'description',
					width: '25',
					widthUnit: '%',
					align: 'left'
				},{
					title: '状态',
					field: 'status',
					width: '10',
					widthUnit: '%',
					align: 'center',
					formatter: function(value, row, index) {
						if (value === 1) {
							return '<span class="text-green">${I18n.system_normal}</span>';
						} else {
							return '<span class="text-red">${I18n.system_disable}</span>';
						}
					}
				},{
					title: '联系人',
					field: 'contactName',
					width: '15',
					widthUnit: '%',
					align: 'left'
				}
			]
		});

		/**
		 * init delete
		 */
		$.adminTable.initDelete({
			url: base_url + "/tenant/delete"
		});

		/**
		 * init add
		 */
		$.adminTable.initAdd( {
			url: base_url + "/tenant/insert",
			rules : {
				tenantCode : {
					required : true,
					rangelength:[2, 64]
				},
				tenantName : {
					required : true,
					rangelength:[2, 128]
				}
			},
			messages : {
				tenantCode : {
					required : '请输入租户编码',
					rangelength: '租户编码长度限制为2-64'
				},
				tenantName : {
					required : '请输入租户名称',
					rangelength: '租户名称长度限制为2-128'
				}
			},
			writeFormData: function() {
			},
			readFormData: function() {
				return $("#addModal .form").serializeArray();
			}
		});

		/**
		 * init update
		 */
		$.adminTable.initUpdate( {
			url: base_url + "/tenant/update",
			writeFormData: function(row) {
				$("#updateModal .form input[name='id']").val( row.id );
				$("#updateModal .form input[name='tenantCode']").val( row.tenantCode );
				$("#updateModal .form input[name='tenantName']").val( row.tenantName );
				$("#updateModal .form input[name='description']").val( row.description );
				$("#updateModal .form select[name='status']").val( row.status );
				$("#updateModal .form input[name='contactName']").val( row.contactName );
				$("#updateModal .form input[name='contactPhone']").val( row.contactPhone );
				$("#updateModal .form input[name='contactEmail']").val( row.contactEmail );
			},
			readFormData: function() {
				return $("#updateModal .form").serializeArray();
			}
		});

	});

</script>
<!-- 3-script end -->

</body>
</html>
